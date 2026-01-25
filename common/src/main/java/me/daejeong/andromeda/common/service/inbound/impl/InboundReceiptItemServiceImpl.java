package me.daejeong.andromeda.common.service.inbound.impl;

import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inbound.InboundReceiptItem;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptItemRepository;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 입고 접수 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboundReceiptItemServiceImpl implements InboundReceiptItemService {

  private final InboundReceiptItemRepository inboundReceiptItemRepository;
  private final InboundReceiptRepository inboundReceiptRepository;
  private final ProductRepository productRepository;
  private final LocationRepository locationRepository;

  @Override
  public List<InboundReceiptItemInfo> getInboundReceiptItems(
      Long receiptId, ServiceContext context) {
    // 입고 접수 존재 여부 확인
    inboundReceiptRepository
        .findById(receiptId)
        .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 해당 입고 접수의 품목 목록 조회
    var items = inboundReceiptItemRepository.findByInboundReceiptId(receiptId);
    return items.stream().map(this::toInfo).toList();
  }

  @Override
  @Transactional
  public InboundReceiptItemInfo addInboundReceiptItem(
      Long receiptId, CreateInboundReceiptItemCommand command, ServiceContext context) {
    // 입고 접수 조회
    var inboundReceipt =
        inboundReceiptRepository
            .findById(receiptId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 제품 조회
    var product =
        productRepository
            .findById(command.productId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_001));

    // 입고 품목 생성
    var item =
        InboundReceiptItem.builder()
            .inboundReceipt(inboundReceipt)
            .product(product)
            .receivedQuantity(command.receivedQuantity())
            .unitSnapshot(command.unit())
            .conversionRateSnapshot(BigDecimal.ONE) // 기본 변환 비율
            .notes(command.notes())
            .build();

    var saved = inboundReceiptItemRepository.save(item);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public InboundReceiptItemInfo updateInboundReceiptItem(
      Long receiptId,
      Long itemId,
      UpdateInboundReceiptItemCommand command,
      ServiceContext context) {
    // 입고 접수 존재 여부 확인
    inboundReceiptRepository
        .findById(receiptId)
        .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 입고 품목 조회
    var item =
        inboundReceiptItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 품목 수정
    item.update(
        command.receivedQuantity(),
        command.unit(),
        BigDecimal.ONE, // 변환 비율은 별도 로직 필요
        item.getLotNumber(),
        item.getManufactureDate(),
        item.getExpirationDate(),
        item.getLocation(),
        command.notes());

    return toInfo(item);
  }

  @Override
  @Transactional
  public void deleteInboundReceiptItem(Long receiptId, Long itemId, ServiceContext context) {
    // 입고 접수 존재 여부 확인
    inboundReceiptRepository
        .findById(receiptId)
        .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 입고 품목 조회
    var item =
        inboundReceiptItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 품목 삭제
    inboundReceiptItemRepository.delete(item);
  }

  @Override
  @Transactional
  public InboundReceiptItemInfo inspectInboundReceiptItem(
      Long receiptId,
      Long itemId,
      InspectInboundReceiptItemCommand command,
      ServiceContext context) {
    // 입고 접수 존재 여부 확인
    inboundReceiptRepository
        .findById(receiptId)
        .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 입고 품목 조회
    var item =
        inboundReceiptItemRepository
            .findById(itemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 로케이션 조회 (선택적)
    if (command.locationId() != null) {
      var location =
          locationRepository
              .findById(command.locationId())
              .orElseThrow(() -> new BusinessException(ErrorCode.INVENTORY_001));
      item.update(
          item.getReceivedQuantity(),
          item.getUnitSnapshot(),
          item.getConversionRateSnapshot(),
          command.lotNumber() != null ? command.lotNumber() : item.getLotNumber(),
          command.manufactureDate() != null ? command.manufactureDate() : item.getManufactureDate(),
          command.expirationDate() != null ? command.expirationDate() : item.getExpirationDate(),
          location,
          command.notes() != null ? command.notes() : item.getNotes());
    }

    // 검수 수행
    item.inspect(command.acceptedQuantity(), command.rejectedQuantity());

    return toInfo(item);
  }

  /** 엔티티를 Info DTO로 변환 */
  private InboundReceiptItemInfo toInfo(InboundReceiptItem item) {
    var product = item.getProduct();
    var location = item.getLocation();
    var lot = item.getLot();

    return InboundReceiptItemInfo.builder()
        .id(item.getId())
        .purchaseOrderItemId(
            item.getPurchaseOrderItem() != null ? item.getPurchaseOrderItem().getId() : null)
        .productId(product.getId())
        .productCode(product.getCode())
        .productName(product.getName())
        .receivedQuantity(item.getReceivedQuantity())
        .unitSnapshot(item.getUnitSnapshot())
        .conversionRateSnapshot(item.getConversionRateSnapshot())
        .acceptedQuantity(item.getAcceptedQuantity())
        .rejectedQuantity(item.getRejectedQuantity())
        .baseQuantity(item.getBaseQuantity())
        .lotId(lot != null ? lot.getId() : null)
        .lotNumber(item.getLotNumber())
        .manufactureDate(item.getManufactureDate())
        .expirationDate(item.getExpirationDate())
        .locationId(location != null ? location.getId() : null)
        .locationCode(location != null ? location.getCode() : null)
        .notes(item.getNotes())
        .build();
  }
}
