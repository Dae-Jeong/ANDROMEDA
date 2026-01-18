package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.OutboundShipmentFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipment;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.OutboundShipmentFixture;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("OutboundShipmentServiceImpl")
@ExtendWith(MockitoExtension.class)
class OutboundShipmentServiceImplTest {

  @InjectMocks private OutboundShipmentServiceImpl outboundShipmentService;

  @Mock private OutboundShipmentRepository outboundShipmentRepository;
  @Mock private SalesOrderRepository salesOrderRepository;

  // ==================== getOutboundShipments ====================

  @Nested
  @DisplayName("getOutboundShipments 메서드는")
  class GetOutboundShipments {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getOutboundShipments() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      OutboundShipmentSearchCondition condition = OutboundShipmentFixture.emptyCondition();
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.getOutboundShipments(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getOutboundShipment ====================

  @Nested
  @DisplayName("getOutboundShipment 메서드는")
  class GetOutboundShipment {

    @Nested
    @DisplayName("존재하는 출고 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 출고가 존재함 When: getOutboundShipment(1L) 호출 Then: 해당 출고 정보 반환 */
      @Test
      @DisplayName("출고 정보를 반환한다")
      void returnsOutboundShipmentInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);
        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));

        // when
        var result = outboundShipmentService.getOutboundShipment(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.shipmentNumber()).isEqualTo("OS-2024-001");
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.salesOrderId()).isEqualTo(1L);
        assertThat(result.customerId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고 ID로 조회하면")
    class WithNonExistingId {

      /**
       * Given: ID가 999인 출고가 존재하지 않음 When: getOutboundShipment(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> outboundShipmentService.getOutboundShipment(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createOutboundShipment ====================

  @Nested
  @DisplayName("createOutboundShipment 메서드는")
  class CreateOutboundShipment {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * Given: 존재하는 판매 주문 ID를 가진 생성 커맨드 When: createOutboundShipment() 호출 Then: 출고가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("출고를 생성하고 정보를 반환한다")
      void createsAndReturnsOutboundShipmentInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var command = createOutboundShipmentCommand(1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(outboundShipmentRepository.save(any(OutboundShipment.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, OutboundShipment.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = outboundShipmentService.createOutboundShipment(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.salesOrderId()).isEqualTo(1L);
        assertThat(result.customerId()).isEqualTo(1L);
        assertThat(result.deliveryAddress()).isEqualTo(command.deliveryAddress());
        assertThat(result.notes()).isEqualTo(command.notes());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(OutboundShipment.class);
        then(outboundShipmentRepository).should().save(captor.capture());
        var savedOutbound = captor.getValue();
        assertThat(savedOutbound.getDeliveryAddress()).isEqualTo(command.deliveryAddress());
        assertThat(savedOutbound.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 판매 주문 ID로 호출하면")
    class WithNonExistingSalesOrderId {

      /**
       * Given: 존재하지 않는 판매 주문 ID 999 When: createOutboundShipment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createOutboundShipmentCommand(999L);
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> outboundShipmentService.createOutboundShipment(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteOutboundShipment ====================

  @Nested
  @DisplayName("deleteOutboundShipment 메서드는")
  class DeleteOutboundShipment {

    @Nested
    @DisplayName("존재하는 출고를 삭제하면")
    class WithExistingOutbound {

      /**
       * Given: ID가 1인 PENDING 상태의 출고가 존재함 When: deleteOutboundShipment() 호출 Then: 출고가 취소됨 (soft
       * delete)
       */
      @Test
      @DisplayName("출고를 취소한다")
      void cancelsOutboundShipment() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);
        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));

        // when
        outboundShipmentService.deleteOutboundShipment(1L, context);

        // then
        assertThat(outboundShipment.getStatus()).isEqualTo("CANCELLED");
        assertThat(outboundShipment.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고를 삭제하면")
    class WithNonExistingOutbound {

      /**
       * Given: ID가 999인 출고가 존재하지 않음 When: deleteOutboundShipment() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> outboundShipmentService.deleteOutboundShipment(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== shipOutbound (미구현 유지) ====================

  @Nested
  @DisplayName("shipOutbound 메서드는")
  class ShipOutbound {

    /**
     * Given: 출고 ID, 발송 커맨드, 컨텍스트가 주어짐 When: shipOutbound() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long outboundShipmentId = 1L;
      var command = shipOutboundCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.shipOutbound(outboundShipmentId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== completeOutbound (미구현 유지) ====================

  @Nested
  @DisplayName("completeOutbound 메서드는")
  class CompleteOutbound {

    /**
     * Given: 출고 ID, 완료 커맨드, 컨텍스트가 주어짐 When: completeOutbound() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long outboundShipmentId = 1L;
      var command = completeOutboundCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.completeOutbound(outboundShipmentId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getShipmentTracking (미구현 유지) ====================

  @Nested
  @DisplayName("getShipmentTracking 메서드는")
  class GetShipmentTracking {

    /**
     * Given: 출고 ID와 컨텍스트가 주어짐 When: getShipmentTracking() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long outboundShipmentId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.getShipmentTracking(outboundShipmentId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
