package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import me.daejeong.andromeda.common.domain.inbound.InboundReceipt;
import me.daejeong.andromeda.common.domain.inbound.InboundReceiptItem;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.dto.inbound.CompleteInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptItemCommand;

/** 입고 접수 테스트 픽스처 */
public class InboundReceiptFixture {

  /** 기본 입고 접수 엔티티 생성 */
  public static InboundReceipt inboundReceipt(Supplier supplier) {
    return InboundReceipt.builder()
        .receiptNumber("IR-2024-001")
        .supplier(supplier)
        .receivedDate(LocalDate.now())
        .notes("테스트 입고")
        .createdBy(1L)
        .build();
  }

  /** 발주서 연동 입고 접수 생성 */
  public static InboundReceipt inboundReceipt(Supplier supplier, PurchaseOrder purchaseOrder) {
    return InboundReceipt.builder()
        .receiptNumber("IR-2024-002")
        .supplier(supplier)
        .purchaseOrder(purchaseOrder)
        .receivedDate(LocalDate.now())
        .notes("발주서 연동 입고")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 입고 번호 입고 접수 생성 */
  public static InboundReceipt inboundReceipt(Supplier supplier, String receiptNumber) {
    return InboundReceipt.builder()
        .receiptNumber(receiptNumber)
        .supplier(supplier)
        .receivedDate(LocalDate.now())
        .createdBy(1L)
        .build();
  }

  /** 입고 품목 엔티티 생성 */
  public static InboundReceiptItem inboundReceiptItem(InboundReceipt receipt, Product product) {
    return InboundReceiptItem.builder()
        .inboundReceipt(receipt)
        .product(product)
        .receivedQuantity(BigDecimal.valueOf(100))
        .unitSnapshot("EA")
        .conversionRateSnapshot(BigDecimal.ONE)
        .lotNumber("LOT-2024-001")
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusYears(1))
        .notes("테스트 입고 품목")
        .build();
  }

  /** 로케이션 포함 입고 품목 생성 */
  public static InboundReceiptItem inboundReceiptItem(
      InboundReceipt receipt, Product product, Location location) {
    return InboundReceiptItem.builder()
        .inboundReceipt(receipt)
        .product(product)
        .receivedQuantity(BigDecimal.valueOf(100))
        .unitSnapshot("EA")
        .conversionRateSnapshot(BigDecimal.ONE)
        .lotNumber("LOT-2024-001")
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusYears(1))
        .location(location)
        .notes("테스트 입고 품목")
        .build();
  }

  /** 입고 접수 생성 커맨드 */
  public static CreateInboundReceiptCommand createInboundReceiptCommand(Long supplierId) {
    return CreateInboundReceiptCommand.builder()
        .supplierId(supplierId)
        .purchaseOrderId(null)
        .receivedDate(LocalDate.now())
        .notes("신규 입고")
        .build();
  }

  /** 입고 접수 수정 커맨드 */
  public static UpdateInboundReceiptCommand updateInboundReceiptCommand() {
    return UpdateInboundReceiptCommand.builder()
        .receivedDate(LocalDate.now().plusDays(1))
        .notes("수정된 입고")
        .build();
  }

  /** 입고 검수 커맨드 */
  public static InspectInboundReceiptCommand inspectInboundReceiptCommand() {
    return InspectInboundReceiptCommand.builder().items(List.of()).inspectionNotes("검수 완료").build();
  }

  /** 입고 검수 커맨드 (품목 포함) */
  public static InspectInboundReceiptCommand inspectInboundReceiptCommand(
      List<InspectInboundReceiptItemCommand> items) {
    return InspectInboundReceiptCommand.builder().items(items).inspectionNotes("검수 완료").build();
  }

  /** 입고 완료 커맨드 */
  public static CompleteInboundReceiptCommand completeInboundReceiptCommand() {
    return CompleteInboundReceiptCommand.builder().completionNotes("입고 완료").build();
  }

  /** 입고 검색 조건 (전체) */
  public static InboundReceiptSearchCondition emptyCondition() {
    return InboundReceiptSearchCondition.builder().build();
  }

  /** 입고 검색 조건 (상태) */
  public static InboundReceiptSearchCondition statusCondition(String status) {
    return InboundReceiptSearchCondition.builder().status(status).build();
  }

  /** 입고 검색 조건 (공급사 ID) */
  public static InboundReceiptSearchCondition supplierCondition(Long supplierId) {
    return InboundReceiptSearchCondition.builder().supplierId(supplierId).build();
  }

  /** 입고 품목 생성 커맨드 */
  public static CreateInboundReceiptItemCommand createInboundReceiptItemCommand(Long productId) {
    return CreateInboundReceiptItemCommand.builder()
        .productId(productId)
        .receivedQuantity(BigDecimal.valueOf(100))
        .unit("EA")
        .notes("신규 입고 품목")
        .build();
  }

  /** 발주 품목 연결 입고 품목 생성 커맨드 */
  public static CreateInboundReceiptItemCommand createInboundReceiptItemCommandWithPurchaseItem(
      Long purchaseOrderItemId, Long productId) {
    return CreateInboundReceiptItemCommand.builder()
        .purchaseOrderItemId(purchaseOrderItemId)
        .productId(productId)
        .receivedQuantity(BigDecimal.valueOf(50))
        .unit("EA")
        .notes("발주 연결 품목")
        .build();
  }

  /** 입고 품목 수정 커맨드 */
  public static UpdateInboundReceiptItemCommand updateInboundReceiptItemCommand() {
    return UpdateInboundReceiptItemCommand.builder()
        .receivedQuantity(BigDecimal.valueOf(150))
        .unit("BOX")
        .notes("수정된 입고 품목")
        .build();
  }

  /** 입고 품목 검수 커맨드 */
  public static InspectInboundReceiptItemCommand inspectInboundReceiptItemCommand(
      Long itemId, BigDecimal acceptedQty, BigDecimal rejectedQty) {
    return InspectInboundReceiptItemCommand.builder()
        .inboundReceiptItemId(itemId)
        .acceptedQuantity(acceptedQty)
        .rejectedQuantity(rejectedQty)
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusYears(1))
        .lotNumber("LOT-INSPECT-001")
        .locationId(1L)
        .notes("검수 완료")
        .build();
  }

  /** 전량 양품 검수 커맨드 */
  public static InspectInboundReceiptItemCommand acceptAllInspectionCommand(Long itemId) {
    return InspectInboundReceiptItemCommand.builder()
        .inboundReceiptItemId(itemId)
        .acceptedQuantity(BigDecimal.valueOf(100))
        .rejectedQuantity(BigDecimal.ZERO)
        .manufactureDate(LocalDate.now().minusDays(30))
        .expirationDate(LocalDate.now().plusYears(1))
        .locationId(1L)
        .build();
  }
}
