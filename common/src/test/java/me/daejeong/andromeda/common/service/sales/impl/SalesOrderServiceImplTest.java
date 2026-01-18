package me.daejeong.andromeda.common.service.sales.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.SalesOrderFixture;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.partner.CustomerRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("SalesOrderServiceImpl")
@ExtendWith(MockitoExtension.class)
class SalesOrderServiceImplTest {

  @InjectMocks private SalesOrderServiceImpl salesOrderService;

  @Mock private SalesOrderRepository salesOrderRepository;
  @Mock private CustomerRepository customerRepository;
  @Mock private OutboundShipmentRepository outboundShipmentRepository;

  // ==================== getSalesOrder ====================

  @Nested
  @DisplayName("getSalesOrder 메서드는")
  class GetSalesOrder {

    @Nested
    @DisplayName("존재하는 주문 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 판매 주문이 존재함 When: getSalesOrder(1L) 호출 Then: 해당 주문 정보 반환 */
      @Test
      @DisplayName("주문 정보를 반환한다")
      void returnsSalesOrderInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));

        // when
        var result = salesOrderService.getSalesOrder(1L);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.orderNumber()).isEqualTo("SO-2024-001");
        assertThat(result.customerId()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.deliveryAddress()).isEqualTo("서울시 강남구 테헤란로 123");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 주문이 존재하지 않음 When: getSalesOrder(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.getSalesOrder(999L))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createSalesOrder ====================

  @Nested
  @DisplayName("createSalesOrder 메서드는")
  class CreateSalesOrder {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 유효한 고객 ID를 가진 생성 커맨드 When: createSalesOrder() 호출 Then: 주문이 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("주문을 생성하고 정보를 반환한다")
      void createsAndReturnsSalesOrderInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var command = createSalesOrderCommand(1L);
        var context = adminContext();

        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));
        given(salesOrderRepository.save(any(SalesOrder.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, SalesOrder.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = salesOrderService.createSalesOrder(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.customerId()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.deliveryAddress()).isEqualTo(command.deliveryAddress());
        assertThat(result.notes()).isEqualTo(command.notes());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(SalesOrder.class);
        then(salesOrderRepository).should().save(captor.capture());
        var savedOrder = captor.getValue();
        assertThat(savedOrder.getCustomer()).isEqualTo(customer);
        assertThat(savedOrder.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 고객 ID로 호출하면")
    class WithNonExistingCustomerId {

      /** Given: 존재하지 않는 고객 ID When: createSalesOrder() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createSalesOrderCommand(999L);
        var context = adminContext();

        given(customerRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.createSalesOrder(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateSalesOrder ====================

  @Nested
  @DisplayName("updateSalesOrder 메서드는")
  class UpdateSalesOrder {

    @Nested
    @DisplayName("존재하는 PENDING 주문을 수정하면")
    class WithExistingPendingOrder {

      /** Given: ID가 1인 PENDING 상태의 주문이 존재함 When: updateSalesOrder() 호출 Then: 주문 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 주문 정보를 반환한다")
      void updatesAndReturnsSalesOrderInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var newCustomer = secondCustomer();
        ReflectionTestUtils.setField(newCustomer, "id", 2L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var command = updateSalesOrderCommand(2L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(customerRepository.findById(2L)).willReturn(Optional.of(newCustomer));

        // when
        var result = salesOrderService.updateSalesOrder(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.customerId()).isEqualTo(2L);
        assertThat(result.deliveryAddress()).isEqualTo(command.deliveryAddress());
        assertThat(result.notes()).isEqualTo(command.notes());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문을 수정하면")
    class WithNonExistingOrder {

      /** Given: ID가 999인 주문이 존재하지 않음 When: updateSalesOrder() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateSalesOrderCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.updateSalesOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 고객 ID로 수정하면")
    class WithNonExistingCustomerId {

      /**
       * Given: 주문은 존재하지만 수정할 고객 ID가 존재하지 않음 When: updateSalesOrder() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var command = updateSalesOrderCommand(999L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(customerRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.updateSalesOrder(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteSalesOrder ====================

  @Nested
  @DisplayName("deleteSalesOrder 메서드는")
  class DeleteSalesOrder {

    @Nested
    @DisplayName("존재하는 PENDING 주문을 삭제하면")
    class WithExistingPendingOrder {

      /** Given: ID가 1인 PENDING 상태의 주문이 존재함 When: deleteSalesOrder() 호출 Then: 주문이 삭제됨 */
      @Test
      @DisplayName("주문을 삭제한다")
      void deletesOrder() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));

        // when
        salesOrderService.deleteSalesOrder(1L, context);

        // then
        then(salesOrderRepository).should().delete(salesOrder);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문을 삭제하면")
    class WithNonExistingOrder {

      /** Given: ID가 999인 주문이 존재하지 않음 When: deleteSalesOrder() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.deleteSalesOrder(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("PENDING이 아닌 주문을 삭제하면")
    class WithNonPendingOrder {

      /** Given: CONFIRMED 상태의 주문 When: deleteSalesOrder() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        salesOrder.confirm(1L); // CONFIRMED 상태로 변경
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));

        // when & then
        assertThatThrownBy(() -> salesOrderService.deleteSalesOrder(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== 미구현 메서드들 ====================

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
      var condition = SalesOrderFixture.emptyCondition();
      var page = defaultPage();

      // when & then
      assertThatThrownBy(() -> salesOrderService.getSalesOrders(condition, page))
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
