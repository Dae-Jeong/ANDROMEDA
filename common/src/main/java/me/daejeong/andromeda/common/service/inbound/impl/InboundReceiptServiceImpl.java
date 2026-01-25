package me.daejeong.andromeda.common.service.inbound.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.inbound.InboundReceipt;
import me.daejeong.andromeda.common.dto.inbound.CompleteInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 입고 접수 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboundReceiptServiceImpl implements InboundReceiptService {

  private final InboundReceiptRepository inboundReceiptRepository;
  private final SupplierRepository supplierRepository;

  /** 입고 번호 생성용 카운터 (실제 환경에서는 시퀀스 또는 별도 서비스 사용 권장) */
  private static final AtomicLong receiptCounter = new AtomicLong(1);

  @Override
  public List<InboundReceiptInfo> getInboundReceipts(
      InboundReceiptSearchCondition condition, PageRequest page, ServiceContext context) {
    // TODO: 검색 조건 적용 로직 추가 필요
    var inboundReceipts = inboundReceiptRepository.findAll();
    return inboundReceipts.stream().map(this::toInfo).toList();
  }

  @Override
  public InboundReceiptInfo getInboundReceipt(Long id, ServiceContext context) {
    var inboundReceipt =
        inboundReceiptRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    return toInfo(inboundReceipt);
  }

  @Override
  @Transactional
  public InboundReceiptInfo createInboundReceipt(
      CreateInboundReceiptCommand command, ServiceContext context) {
    // 공급사 조회
    var supplier =
        supplierRepository
            .findById(command.supplierId())
            .orElseThrow(() -> new BusinessException(ErrorCode.PARTNER_003));

    // 입고 번호 생성
    var receiptNumber = generateReceiptNumber();

    // 입고 접수 생성
    var inboundReceipt =
        InboundReceipt.builder()
            .receiptNumber(receiptNumber)
            .supplier(supplier)
            .receivedDate(command.receivedDate())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = inboundReceiptRepository.save(inboundReceipt);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public InboundReceiptInfo updateInboundReceipt(
      Long id, UpdateInboundReceiptCommand command, ServiceContext context) {
    var inboundReceipt =
        inboundReceiptRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // PENDING 상태에서만 수정 가능 (엔티티의 update 메서드에서 상태 검증)
    inboundReceipt.update(
        inboundReceipt.getSupplier(), command.receivedDate(), command.notes(), context.userId());

    return toInfo(inboundReceipt);
  }

  @Override
  @Transactional
  public void deleteInboundReceipt(Long id, ServiceContext context) {
    var inboundReceipt =
        inboundReceiptRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // 소프트 삭제: 취소 상태로 변경
    inboundReceipt.cancel(context.userId());
  }

  @Override
  @Transactional
  public InboundReceiptInfo inspectInboundReceipt(
      Long id, InspectInboundReceiptCommand command, ServiceContext context) {
    var inboundReceipt =
        inboundReceiptRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // PENDING → INSPECTING → INSPECTED 상태 전이
    inboundReceipt.startInspection(context.userId());
    inboundReceipt.completeInspection(context.userId());

    return toInfo(inboundReceipt);
  }

  @Override
  @Transactional
  public InboundReceiptInfo completeInboundReceipt(
      Long id, CompleteInboundReceiptCommand command, ServiceContext context) {
    var inboundReceipt =
        inboundReceiptRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.INBOUND_001));

    // INSPECTED → COMPLETED 상태 전이
    inboundReceipt.complete(context.userId());

    return toInfo(inboundReceipt);
  }

  @Override
  public List<InboundReceiptInfo> getPendingInspection(PageRequest page, ServiceContext context) {
    var pendingReceipts = inboundReceiptRepository.findByStatus("PENDING");
    return pendingReceipts.stream().map(this::toInfo).toList();
  }

  /** 입고 번호 생성 */
  private String generateReceiptNumber() {
    var now = LocalDateTime.now();
    var datePrefix = now.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    var sequence = receiptCounter.getAndIncrement();
    return String.format("IR-%s-%04d", datePrefix, sequence);
  }

  /** 엔티티를 Info DTO로 변환 */
  private InboundReceiptInfo toInfo(InboundReceipt inboundReceipt) {
    var supplier = inboundReceipt.getSupplier();
    var purchaseOrder = inboundReceipt.getPurchaseOrder();

    return InboundReceiptInfo.builder()
        .id(inboundReceipt.getId())
        .receiptNumber(inboundReceipt.getReceiptNumber())
        .purchaseOrderId(purchaseOrder != null ? purchaseOrder.getId() : null)
        .purchaseOrderNumber(purchaseOrder != null ? purchaseOrder.getOrderNumber() : null)
        .supplierId(supplier.getId())
        .supplierCode(supplier.getCode())
        .supplierName(supplier.getName())
        .status(inboundReceipt.getStatus())
        .receivedDate(inboundReceipt.getReceivedDate())
        .notes(inboundReceipt.getNotes())
        .items(null) // 단건 조회에서는 별도 로직 필요
        .inspectedBy(inboundReceipt.getInspectedBy())
        .inspectedByName(null) // User 조회 필요 시 별도 서비스 호출
        .inspectedAt(inboundReceipt.getInspectedAt())
        .createdAt(inboundReceipt.getCreatedAt())
        .createdBy(inboundReceipt.getCreatedBy())
        .createdByName(null) // User 조회 필요 시 별도 서비스 호출
        .updatedAt(inboundReceipt.getUpdatedAt())
        .updatedBy(inboundReceipt.getUpdatedBy())
        .build();
  }
}
