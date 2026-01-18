package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CancelPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderSearchCondition;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseOrderCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderCommand;

/** 발주서 테스트 픽스처 */
public class PurchaseOrderFixture {

  /** 기본 발주서 엔티티 생성 */
  public static PurchaseOrder purchaseOrder(Supplier supplier) {
    return PurchaseOrder.builder()
        .orderNumber("PO-2024-001")
        .supplier(supplier)
        .expectedDeliveryDate(LocalDate.now().plusDays(7))
        .notes("테스트 발주서")
        .createdBy(1L)
        .build();
  }

  /** ID가 설정된 발주서 엔티티 생성 (ReflectionTestUtils 사용 필요) */
  public static PurchaseOrder purchaseOrderWithId(Supplier supplier, Long id) {
    return PurchaseOrder.builder()
        .orderNumber("PO-2024-" + String.format("%03d", id))
        .supplier(supplier)
        .expectedDeliveryDate(LocalDate.now().plusDays(7))
        .notes("테스트 발주서 " + id)
        .createdBy(1L)
        .build();
  }

  /** 커스텀 주문 번호 발주서 생성 */
  public static PurchaseOrder purchaseOrder(Supplier supplier, String orderNumber) {
    return PurchaseOrder.builder()
        .orderNumber(orderNumber)
        .supplier(supplier)
        .expectedDeliveryDate(LocalDate.now().plusDays(7))
        .createdBy(1L)
        .build();
  }

  /** 발주서 생성 커맨드 */
  public static CreatePurchaseOrderCommand createPurchaseOrderCommand(Long supplierId) {
    return CreatePurchaseOrderCommand.builder()
        .supplierId(supplierId)
        .expectedDeliveryDate(LocalDate.now().plusDays(14))
        .items(List.of())
        .notes("신규 발주서")
        .build();
  }

  /** 품목이 포함된 발주서 생성 커맨드 */
  public static CreatePurchaseOrderCommand createPurchaseOrderCommandWithItems(Long supplierId) {
    return CreatePurchaseOrderCommand.builder()
        .supplierId(supplierId)
        .expectedDeliveryDate(LocalDate.now().plusDays(14))
        .items(
            List.of(
                CreatePurchaseOrderItemCommand.builder()
                    .productId(1L)
                    .quantity(new BigDecimal("100"))
                    .unit("EA")
                    .unitPrice(new BigDecimal("1000"))
                    .notes("테스트 품목")
                    .build()))
        .notes("신규 발주서")
        .build();
  }

  /** 발주서 수정 커맨드 */
  public static UpdatePurchaseOrderCommand updatePurchaseOrderCommand() {
    return UpdatePurchaseOrderCommand.builder()
        .supplierId(1L)
        .expectedDeliveryDate(LocalDate.now().plusDays(10))
        .notes("수정된 발주서")
        .build();
  }

  /** 커스텀 발주서 수정 커맨드 */
  public static UpdatePurchaseOrderCommand updatePurchaseOrderCommand(Long supplierId) {
    return UpdatePurchaseOrderCommand.builder()
        .supplierId(supplierId)
        .expectedDeliveryDate(LocalDate.now().plusDays(10))
        .notes("수정된 발주서")
        .build();
  }

  /** 발주서 승인 커맨드 */
  public static ApprovePurchaseOrderCommand approvePurchaseOrderCommand() {
    return new ApprovePurchaseOrderCommand("승인 처리합니다");
  }

  /** 발주서 반려 커맨드 */
  public static RejectPurchaseOrderCommand rejectPurchaseOrderCommand() {
    return new RejectPurchaseOrderCommand("재고 부족으로 반려");
  }

  /** 발주서 취소 커맨드 */
  public static CancelPurchaseOrderCommand cancelPurchaseOrderCommand() {
    return new CancelPurchaseOrderCommand("공급사 사정으로 취소");
  }

  /** 발주서 검색 조건 (전체) */
  public static PurchaseOrderSearchCondition emptyCondition() {
    return PurchaseOrderSearchCondition.builder().build();
  }

  /** 발주서 검색 조건 (상태) */
  public static PurchaseOrderSearchCondition statusCondition(String status) {
    return PurchaseOrderSearchCondition.builder().status(status).build();
  }

  /** 발주서 검색 조건 (공급사 ID) */
  public static PurchaseOrderSearchCondition supplierCondition(Long supplierId) {
    return PurchaseOrderSearchCondition.builder().supplierId(supplierId).build();
  }
}
