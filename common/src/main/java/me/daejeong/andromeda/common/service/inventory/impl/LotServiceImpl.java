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
    throw new UnsupportedOperationException("Not implemented yet");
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
            .findByIdAndDeletedAtIsNull(command.productId())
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
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryTransactionInfo> getLotTransactions(
      Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<LotInfo> getExpiringSoonLots(PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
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
