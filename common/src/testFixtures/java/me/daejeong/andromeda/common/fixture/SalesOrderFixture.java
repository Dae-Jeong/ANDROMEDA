package me.daejeong.andromeda.common.fixture;

import java.time.LocalDate;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.dto.sales.CancelSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.ConfirmSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderCommand;

/** 판매 주문 테스트 픽스처 */
public class SalesOrderFixture {

  /** 기본 판매 주문 엔티티 생성 */
  public static SalesOrder salesOrder(Customer customer) {
    return SalesOrder.builder()
        .orderNumber("SO-2024-001")
        .customer(customer)
        .requestedDeliveryDate(LocalDate.now().plusDays(7))
        .deliveryAddress("서울시 강남구 테헤란로 123")
        .notes("테스트 주문")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 주문 번호 판매 주문 생성 */
  public static SalesOrder salesOrder(Customer customer, String orderNumber) {
    return SalesOrder.builder()
        .orderNumber(orderNumber)
        .customer(customer)
        .requestedDeliveryDate(LocalDate.now().plusDays(7))
        .deliveryAddress("서울시 강남구")
        .createdBy(1L)
        .build();
  }

  /** 판매 주문 생성 커맨드 */
  public static CreateSalesOrderCommand createSalesOrderCommand(Long customerId) {
    return CreateSalesOrderCommand.builder()
        .customerId(customerId)
        .requestedDeliveryDate(LocalDate.now().plusDays(14))
        .deliveryAddress("서울시 송파구 올림픽로 456")
        .notes("신규 주문")
        .build();
  }

  /** 판매 주문 수정 커맨드 */
  public static UpdateSalesOrderCommand updateSalesOrderCommand() {
    return UpdateSalesOrderCommand.builder()
        .customerId(1L)
        .requestedDeliveryDate(LocalDate.now().plusDays(10))
        .deliveryAddress("서울시 강동구 천호대로 789")
        .notes("수정된 주문")
        .build();
  }

  /** 판매 주문 수정 커맨드 (고객 ID 지정) */
  public static UpdateSalesOrderCommand updateSalesOrderCommand(Long customerId) {
    return UpdateSalesOrderCommand.builder()
        .customerId(customerId)
        .requestedDeliveryDate(LocalDate.now().plusDays(10))
        .deliveryAddress("서울시 강동구 천호대로 789")
        .notes("수정된 주문")
        .build();
  }

  /** 판매 주문 확정 커맨드 */
  public static ConfirmSalesOrderCommand confirmSalesOrderCommand() {
    return new ConfirmSalesOrderCommand("확정 처리합니다");
  }

  /** 판매 주문 취소 커맨드 */
  public static CancelSalesOrderCommand cancelSalesOrderCommand() {
    return new CancelSalesOrderCommand("고객 요청으로 취소");
  }

  /** 판매 주문 검색 조건 (전체) */
  public static SalesOrderSearchCondition emptyCondition() {
    return SalesOrderSearchCondition.builder().build();
  }

  /** 판매 주문 검색 조건 (상태) */
  public static SalesOrderSearchCondition statusCondition(String status) {
    return SalesOrderSearchCondition.builder().status(status).build();
  }

  /** 판매 주문 검색 조건 (고객 ID) */
  public static SalesOrderSearchCondition customerCondition(Long customerId) {
    return SalesOrderSearchCondition.builder().customerId(customerId).build();
  }
}
