package me.daejeong.andromeda.common.fixture;

import java.time.LocalDateTime;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipment;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;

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
    return new ShipOutboundCommand("CJ대한통운", "1234567890");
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
}
