package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.dto.inventory.CreateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LotSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLotCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.repository.inventory.LotRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.service.inventory.LotService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** LOT 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LotServiceImpl implements LotService {

  private final LotRepository lotRepository;
  private final ProductRepository productRepository;
  private final SupplierRepository supplierRepository;
  private final InventoryRepository inventoryRepository;
  private final InventoryTransactionRepository inventoryTransactionRepository;

  @Override
  public List<LotInfo> getLots(
      LotSearchCondition condition, PageRequest page, ServiceContext context) {
    // 제품 ID로 필터링 조건이 있는 경우
    if (condition.productId() != null) {
      return lotRepository.findByProductId(condition.productId()).stream()
          .map(this::toInfo)
          .toList();
    }

    // 전체 조회
    return lotRepository.findAll().stream()
        .filter(
            l -> {
              if (condition.lotNumber() != null
                  && !l.getLotNumber().contains(condition.lotNumber())) {
                return false;
              }
              if (condition.active() != null && !condition.active().equals(l.getActive())) {
                return false;
              }
              return true;
            })
        .map(this::toInfo)
        .toList();
  }

  @Override
  public LotInfo getLot(Long id, ServiceContext context) {
    var lot =
        lotRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_003));

    return toInfo(lot);
  }

  @Override
  @Transactional
  public LotInfo createLot(CreateLotCommand command, ServiceContext context) {
    // 제품 존재 여부 확인
    var product =
        productRepository
            .findByIdAndActiveTrue(command.productId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // LOT 번호 중복 검증
    if (lotRepository.existsByLotNumber(command.lotNumber())) {
      throw new BusinessException(ErrorCode.INVENTORY_012);
    }

    // 공급사 조회 (선택사항)
    var supplier =
        command.supplierId() != null
            ? supplierRepository
                .findById(command.supplierId())
                .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003))
            : null;

    var lot =
        Lot.builder()
            .product(product)
            .lotNumber(command.lotNumber())
            .manufactureDate(command.manufactureDate())
            .expirationDate(command.expirationDate())
            .supplier(supplier)
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = lotRepository.save(lot);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public LotInfo updateLot(Long id, UpdateLotCommand command, ServiceContext context) {
    var lot =
        lotRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_003));

    // update 메서드에는 manufactureDate, expirationDate, supplier, notes가 필요하나
    // UpdateLotCommand에는 expirationDate, notes, active만 있음
    // 기존 값을 유지하면서 필요한 필드만 수정
    lot.update(
        lot.getManufactureDate(),
        command.expirationDate(),
        lot.getSupplier(),
        command.notes(),
        context.userId());

    return toInfo(lot);
  }

  @Override
  @Transactional
  public void deleteLot(Long id, ServiceContext context) {
    var lot =
        lotRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_003));

    // 재고 존재 여부 확인
    if (inventoryRepository.existsByLotId(id)) {
      throw new BusinessException(ErrorCode.INVENTORY_013);
    }

    lot.deactivate(context.userId());
  }

  @Override
  public LotInventoryInfo getLotInventory(Long id, ServiceContext context) {
    var lot =
        lotRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_003));

    var inventories = inventoryRepository.findByLotId(id);

    List<LotInventoryInfo.LocationDetail> locations =
        inventories.stream()
            .map(
                inv ->
                    LotInventoryInfo.LocationDetail.builder()
                        .inventoryId(inv.getId())
                        .warehouseId(inv.getLocation().getWarehouse().getId())
                        .warehouseCode(inv.getLocation().getWarehouse().getCode())
                        .warehouseName(inv.getLocation().getWarehouse().getName())
                        .locationId(inv.getLocation().getId())
                        .locationCode(inv.getLocation().getCode())
                        .quantity(inv.getQuantity())
                        .reservedQuantity(inv.getReservedQuantity())
                        .availableQuantity(inv.getQuantity().subtract(inv.getReservedQuantity()))
                        .build())
            .toList();

    var totalQuantity =
        inventories.stream()
            .map(me.daejeong.andromeda.common.domain.inventory.Inventory::getQuantity)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    var totalReserved =
        inventories.stream()
            .map(me.daejeong.andromeda.common.domain.inventory.Inventory::getReservedQuantity)
            .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

    return LotInventoryInfo.builder()
        .lotId(lot.getId())
        .lotNumber(lot.getLotNumber())
        .productId(lot.getProduct().getId())
        .productCode(lot.getProduct().getCode())
        .productName(lot.getProduct().getName())
        .baseUnitCode(
            lot.getProduct().getBaseUnit() != null
                ? lot.getProduct().getBaseUnit().getCode()
                : null)
        .manufactureDate(lot.getManufactureDate())
        .expirationDate(lot.getExpirationDate())
        .status(lot.getActive() ? "ACTIVE" : "INACTIVE")
        .totalQuantity(totalQuantity)
        .totalReservedQuantity(totalReserved)
        .totalAvailableQuantity(totalQuantity.subtract(totalReserved))
        .locations(locations)
        .build();
  }

  @Override
  public List<InventoryTransactionInfo> getLotTransactions(
      Long id, PageRequest page, ServiceContext context) {
    lotRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_003));

    return inventoryTransactionRepository.findByLotId(id).stream()
        .map(this::toTransactionInfo)
        .toList();
  }

  private InventoryTransactionInfo toTransactionInfo(
      me.daejeong.andromeda.common.domain.inventory.InventoryTransaction tx) {
    var location = tx.getLocation();
    return InventoryTransactionInfo.builder()
        .id(tx.getId())
        .productId(tx.getProduct().getId())
        .productCode(tx.getProduct().getCode())
        .productName(tx.getProduct().getName())
        .lotId(tx.getLot() != null ? tx.getLot().getId() : null)
        .lotNumber(tx.getLot() != null ? tx.getLot().getLotNumber() : null)
        .locationId(location != null ? location.getId() : null)
        .locationCode(location != null ? location.getCode() : null)
        .transactionType(tx.getTransactionType())
        .quantity(tx.getQuantityChange())
        .referenceType(tx.getReferenceType())
        .referenceId(tx.getReferenceId())
        .reason(tx.getReason())
        .transactedAt(tx.getTransactionAt())
        .transactedBy(tx.getCreatedBy())
        .build();
  }

  @Override
  public List<LotInfo> getExpiringSoonLots(PageRequest page, ServiceContext context) {
    // 30일 이내에 만료되는 LOT 조회
    var expirationThreshold = java.time.LocalDate.now().plusDays(30);
    return lotRepository.findByExpirationDateBefore(expirationThreshold).stream()
        .map(this::toInfo)
        .toList();
  }

  private LotInfo toInfo(Lot lot) {
    return LotInfo.builder()
        .id(lot.getId())
        .productId(lot.getProduct().getId())
        .productCode(lot.getProduct().getCode())
        .productName(lot.getProduct().getName())
        .lotNumber(lot.getLotNumber())
        .manufactureDate(lot.getManufactureDate())
        .expirationDate(lot.getExpirationDate())
        .supplierId(lot.getSupplier() != null ? lot.getSupplier().getId() : null)
        .supplierName(lot.getSupplier() != null ? lot.getSupplier().getName() : null)
        .notes(lot.getNotes())
        .active(lot.getActive())
        .createdAt(lot.getCreatedAt())
        .createdBy(lot.getCreatedBy())
        .updatedAt(lot.getUpdatedAt())
        .updatedBy(lot.getUpdatedBy())
        .build();
  }
}
