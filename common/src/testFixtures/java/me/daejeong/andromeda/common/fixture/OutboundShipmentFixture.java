package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipment;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipmentItem;
import me.daejeong.andromeda.common.domain.outbound.PackingTask;
import me.daejeong.andromeda.common.domain.outbound.PickingTask;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;

/** 출고 배송 테스트 픽스처 */
public class OutboundShipmentFixture {

  /** 기본 출고 배송 엔티티 생성 */
  public static OutboundShipment outboundShipment(SalesOrder salesOrder, Customer customer) {
    return OutboundShipment.builder()
        .shipmentNumber("OS-2024-001")
        .salesOrder(salesOrder)
        .customer(customer)
        .deliveryAddress("서울시 강남구 테헤란로 123")
        .notes("테스트 출고")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 출고 번호 출고 배송 생성 */
  public static OutboundShipment outboundShipment(
      SalesOrder salesOrder, Customer customer, String shipmentNumber) {
    return OutboundShipment.builder()
        .shipmentNumber(shipmentNumber)
        .salesOrder(salesOrder)
        .customer(customer)
        .deliveryAddress("서울시 강남구")
        .createdBy(1L)
        .build();
  }

  /** 출고 생성 커맨드 */
  public static CreateOutboundShipmentCommand createOutboundShipmentCommand(Long salesOrderId) {
    return CreateOutboundShipmentCommand.builder()
        .salesOrderId(salesOrderId)
        .deliveryAddress("서울시 송파구 올림픽로 456")
        .notes("신규 출고")
        .build();
  }

  /** 출고 발송 커맨드 */
  public static ShipOutboundCommand shipOutboundCommand() {
    return new ShipOutboundCommand("CJ대한통운", "1234567890", "배송 출발");
  }

  /** 출고 완료 커맨드 */
  public static CompleteOutboundCommand completeOutboundCommand() {
    return new CompleteOutboundCommand(LocalDateTime.now(), "홍길동", "배송 완료");
  }

  /** 출고 검색 조건 (전체) */
  public static OutboundShipmentSearchCondition emptyCondition() {
    return OutboundShipmentSearchCondition.builder().build();
  }

  /** 출고 검색 조건 (상태) */
  public static OutboundShipmentSearchCondition statusCondition(String status) {
    return OutboundShipmentSearchCondition.builder().status(status).build();
  }

  /** 출고 검색 조건 (판매 주문 ID) */
  public static OutboundShipmentSearchCondition salesOrderCondition(Long salesOrderId) {
    return OutboundShipmentSearchCondition.builder().salesOrderId(salesOrderId).build();
  }

  // ========== OutboundShipmentItem ==========

  /** 출고 품목 엔티티 생성 */
  public static OutboundShipmentItem outboundShipmentItem(
      OutboundShipment outboundShipment, SalesOrderItem salesOrderItem, Product product) {
    return OutboundShipmentItem.builder()
        .outboundShipment(outboundShipment)
        .salesOrderItem(salesOrderItem)
        .product(product)
        .shippedQuantity(new BigDecimal("10"))
        .notes("테스트 출고 품목")
        .build();
  }

  /** 출고 품목 생성 커맨드 */
  public static CreateOutboundShipmentItemCommand createOutboundShipmentItemCommand(
      Long salesOrderItemId, Long lotId) {
    return CreateOutboundShipmentItemCommand.builder()
        .salesOrderItemId(salesOrderItemId)
        .lotId(lotId)
        .quantity(new BigDecimal("10"))
        .unit("EA")
        .notes("테스트 품목")
        .build();
  }

  /** 출고 품목 수정 커맨드 */
  public static UpdateOutboundShipmentItemCommand updateOutboundShipmentItemCommand() {
    return UpdateOutboundShipmentItemCommand.builder()
        .quantity(new BigDecimal("20"))
        .notes("수정된 비고")
        .build();
  }

  // ========== PickingTask ==========

  /** 피킹 작업 엔티티 생성 */
  public static PickingTask pickingTask(SalesOrder salesOrder) {
    return PickingTask.builder()
        .taskNumber("PT-2024-001")
        .salesOrder(salesOrder)
        .priority(5)
        .notes("테스트 피킹 작업")
        .createdBy(1L)
        .build();
  }

  /** 피킹 작업 엔티티 생성 (커스텀 작업 번호) */
  public static PickingTask pickingTask(SalesOrder salesOrder, String taskNumber) {
    return PickingTask.builder()
        .taskNumber(taskNumber)
        .salesOrder(salesOrder)
        .priority(5)
        .createdBy(1L)
        .build();
  }

  /** 피킹 작업 생성 커맨드 */
  public static CreatePickingTaskCommand createPickingTaskCommand(Long salesOrderId) {
    return CreatePickingTaskCommand.builder()
        .salesOrderId(salesOrderId)
        .priority(5)
        .notes("신규 피킹 작업")
        .build();
  }

  /** 피킹 작업 검색 조건 (전체) */
  public static PickingTaskSearchCondition emptyPickingTaskCondition() {
    return PickingTaskSearchCondition.builder().build();
  }

  /** 피킹 작업 검색 조건 (상태) */
  public static PickingTaskSearchCondition pickingTaskStatusCondition(String status) {
    return PickingTaskSearchCondition.builder().status(status).build();
  }

  // ========== PackingTask ==========

  /** 패킹 작업 엔티티 생성 */
  public static PackingTask packingTask(PickingTask pickingTask, SalesOrder salesOrder) {
    return PackingTask.builder()
        .taskNumber("PK-2024-001")
        .pickingTask(pickingTask)
        .salesOrder(salesOrder)
        .priority(5)
        .notes("테스트 패킹 작업")
        .createdBy(1L)
        .build();
  }

  /** 패킹 작업 엔티티 생성 (커스텀 작업 번호) */
  public static PackingTask packingTask(
      PickingTask pickingTask, SalesOrder salesOrder, String taskNumber) {
    return PackingTask.builder()
        .taskNumber(taskNumber)
        .pickingTask(pickingTask)
        .salesOrder(salesOrder)
        .priority(5)
        .createdBy(1L)
        .build();
  }

  /** 패킹 작업 생성 커맨드 */
  public static CreatePackingTaskCommand createPackingTaskCommand(Long pickingTaskId) {
    return CreatePackingTaskCommand.builder()
        .pickingTaskId(pickingTaskId)
        .priority(5)
        .notes("신규 패킹 작업")
        .build();
  }

  /** 패킹 작업 검색 조건 (전체) */
  public static PackingTaskSearchCondition emptyPackingTaskCondition() {
    return PackingTaskSearchCondition.builder().build();
  }

  /** 패킹 작업 검색 조건 (상태) */
  public static PackingTaskSearchCondition packingTaskStatusCondition(String status) {
    return PackingTaskSearchCondition.builder().status(status).build();
  }
}
