package me.daejeong.andromeda.common.service.sales.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("SalesOrderServiceImpl")
@ExtendWith(MockitoExtension.class)
class SalesOrderServiceImplTest {

  @InjectMocks private SalesOrderServiceImpl salesOrderService;

  @Mock private SalesOrderRepository salesOrderRepository;
  @Mock private OutboundShipmentRepository outboundShipmentRepository;

  @Nested
  @DisplayName("getSalesOrders 메서드는")
  class GetSalesOrders {

    /**
     * Given: 검색 조건, 페이지 요청이 주어짐 When: getSalesOrders() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = emptyCondition();
      var page = defaultPage();

      // when & then
      assertThatThrownBy(() -> salesOrderService.getSalesOrders(condition, page))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getSalesOrder 메서드는")
  class GetSalesOrder {

    /**
     * Given: 판매 주문 ID가 주어짐 When: getSalesOrder() 호출 Then: UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;

      // when & then
      assertThatThrownBy(() -> salesOrderService.getSalesOrder(salesOrderId))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createSalesOrder 메서드는")
  class CreateSalesOrder {

    /**
     * Given: 판매 주문 생성 커맨드와 컨텍스트가 주어짐 When: createSalesOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command = createSalesOrderCommand(1L);
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> salesOrderService.createSalesOrder(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateSalesOrder 메서드는")
  class UpdateSalesOrder {

    /**
     * Given: 판매 주문 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateSalesOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var command = updateSalesOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> salesOrderService.updateSalesOrder(salesOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteSalesOrder 메서드는")
  class DeleteSalesOrder {

    /**
     * Given: 판매 주문 ID와 컨텍스트가 주어짐 When: deleteSalesOrder() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> salesOrderService.deleteSalesOrder(salesOrderId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("confirmSalesOrder 메서드는")
  class ConfirmSalesOrder {

    /**
     * Given: 판매 주문 ID, 확정 커맨드, 컨텍스트가 주어짐 When: confirmSalesOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var command = confirmSalesOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> salesOrderService.confirmSalesOrder(salesOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("cancelSalesOrder 메서드는")
  class CancelSalesOrder {

    /**
     * Given: 판매 주문 ID, 취소 커맨드, 컨텍스트가 주어짐 When: cancelSalesOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var command = cancelSalesOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> salesOrderService.cancelSalesOrder(salesOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("checkStock 메서드는")
  class CheckStock {

    /** Given: 판매 주문 ID가 주어짐 When: checkStock() 호출 Then: UnsupportedOperationException 발생 (미구현) */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;

      // when & then
      assertThatThrownBy(() -> salesOrderService.checkStock(salesOrderId))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getOutboundShipments 메서드는")
  class GetOutboundShipments {

    /**
     * Given: 판매 주문 ID와 페이지 요청이 주어짐 When: getOutboundShipments() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var page = defaultPage();

      // when & then
      assertThatThrownBy(() -> salesOrderService.getOutboundShipments(salesOrderId, page))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
