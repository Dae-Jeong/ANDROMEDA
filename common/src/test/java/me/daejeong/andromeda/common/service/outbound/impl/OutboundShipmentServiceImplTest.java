package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.OutboundShipmentFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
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

    @Nested
    @DisplayName("출고 데이터가 없을 때")
    class WithNoData {

      /**
       * 출고 목록 조회 - 빈 결과
       *
       * <p>시나리오: 출고 데이터가 없는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 데이터가 없을 때 빈 리스트를 반환하는지 검증
       *
       * <p>Given: 출고 데이터가 없음 When: getOutboundShipments() 호출 Then: 빈 리스트 반환
       */
      @Test
      @DisplayName("빈 리스트를 반환한다")
      void returnsEmptyList() {
        // given
        OutboundShipmentSearchCondition condition = OutboundShipmentFixture.emptyCondition();
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        given(outboundShipmentRepository.findAll()).willReturn(List.of());

        // when
        var result = outboundShipmentService.getOutboundShipments(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("출고 데이터가 있을 때")
    class WithData {

      /**
       * 출고 목록 조회 - 결과 있음
       *
       * <p>시나리오: 출고 데이터가 존재하는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 저장된 출고 데이터가 올바르게 Info DTO로 변환되어 반환되는지 검증
       *
       * <p>Given: 2개의 출고 데이터가 존재함 When: getOutboundShipments() 호출 Then: 2개의 출고 정보가 담긴 리스트 반환
       */
      @Test
      @DisplayName("출고 목록을 반환한다")
      void returnsOutboundShipmentList() {
        // given
        OutboundShipmentSearchCondition condition = OutboundShipmentFixture.emptyCondition();
        PageRequest page = defaultPage();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment1 = outboundShipment(salesOrder, customer, "OS-2024-001");
        ReflectionTestUtils.setField(outboundShipment1, "id", 1L);
        var outboundShipment2 = outboundShipment(salesOrder, customer, "OS-2024-002");
        ReflectionTestUtils.setField(outboundShipment2, "id", 2L);

        given(outboundShipmentRepository.findAll())
            .willReturn(List.of(outboundShipment1, outboundShipment2));

        // when
        var result = outboundShipmentService.getOutboundShipments(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).shipmentNumber()).isEqualTo("OS-2024-001");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).shipmentNumber()).isEqualTo("OS-2024-002");
      }
    }
  }

  // ==================== getOutboundShipment ====================

  @Nested
  @DisplayName("getOutboundShipment 메서드는")
  class GetOutboundShipment {

    @Nested
    @DisplayName("존재하는 출고 ID로 조회하면")
    class WithExistingId {

      /**
       * 존재하는 출고 조회 - 정상 케이스
       *
       * <p>시나리오: 유효한 출고 ID로 단건 조회를 요청하는 상황
       *
       * <p>관점: 출고 엔티티에서 Info DTO로의 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 1인 출고가 존재함 When: getOutboundShipment(1L) 호출 Then: 해당 출고 정보 반환
       */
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
       * 존재하지 않는 출고 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 출고 ID로 조회를 요청하는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 출고가 존재하지 않음 When: getOutboundShipment(999L) 호출 Then: BusinessException
       * 발생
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
       * 출고 생성 - 정상 케이스
       *
       * <p>시나리오: 유효한 판매 주문 ID를 가진 커맨드로 출고를 생성하는 상황
       *
       * <p>관점: 출고 엔티티 생성, 저장, Info DTO 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하는 판매 주문 ID를 가진 생성 커맨드 When: createOutboundShipment() 호출 Then: 출고가 생성되고 정보가 반환됨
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
       * 존재하지 않는 판매 주문으로 출고 생성 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 판매 주문 ID로 출고를 생성하려는 상황
       *
       * <p>관점: 외래 키 참조 무결성 위반 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 판매 주문 ID 999 When: createOutboundShipment() 호출 Then: BusinessException 발생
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
       * 출고 삭제 (취소) - 정상 케이스
       *
       * <p>시나리오: PENDING 상태의 출고를 삭제(취소)하는 상황
       *
       * <p>관점: 소프트 삭제로 상태 변경이 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태의 출고가 존재함 When: deleteOutboundShipment() 호출 Then: 출고가 취소됨 (soft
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
       * 존재하지 않는 출고 삭제 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 출고를 삭제하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 출고가 존재하지 않음 When: deleteOutboundShipment() 호출 Then: BusinessException 발생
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

  // ==================== shipOutbound ====================

  @Nested
  @DisplayName("shipOutbound 메서드는")
  class ShipOutbound {

    @Nested
    @DisplayName("존재하는 PACKING 상태 출고를 발송하면")
    class WithExistingPackingOutbound {

      /**
       * 출고 발송 - 정상 케이스
       *
       * <p>시나리오: PACKING 상태의 출고를 발송 처리하는 상황
       *
       * <p>관점: 출고 상태가 SHIPPED로 변경되고 운송 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 PACKING 상태의 출고가 존재함 When: shipOutbound() 호출 Then: 출고 상태가 SHIPPED로 변경되고 운송
       * 정보가 기록됨
       */
      @Test
      @DisplayName("출고를 발송 처리하고 정보를 반환한다")
      void shipsAndReturnsOutboundShipmentInfo() {
        // given
        Long outboundShipmentId = 1L;
        var command = shipOutboundCommand();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);
        // PENDING -> PICKING -> PACKING 상태 전환
        outboundShipment.startPicking(context.userId());
        outboundShipment.startPacking(context.userId());

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));

        // when
        var result = outboundShipmentService.shipOutbound(outboundShipmentId, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("SHIPPED");
        assertThat(result.carrier()).isEqualTo(command.carrier());
        assertThat(result.trackingNumber()).isEqualTo(command.trackingNumber());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고를 발송하면")
    class WithNonExistingOutbound {

      /**
       * 출고 발송 - 예외 케이스 (미존재 출고)
       *
       * <p>시나리오: 존재하지 않는 출고를 발송 처리하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 출고가 존재하지 않음 When: shipOutbound() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long outboundShipmentId = 999L;
        var command = shipOutboundCommand();
        ServiceContext context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> outboundShipmentService.shipOutbound(outboundShipmentId, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== completeOutbound ====================

  @Nested
  @DisplayName("completeOutbound 메서드는")
  class CompleteOutbound {

    @Nested
    @DisplayName("존재하는 SHIPPED 상태 출고를 완료하면")
    class WithExistingShippedOutbound {

      /**
       * 출고 완료 - 정상 케이스
       *
       * <p>시나리오: SHIPPED 상태의 출고를 배송 완료 처리하는 상황
       *
       * <p>관점: 출고 상태가 DELIVERED로 변경되고 수령인 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 SHIPPED 상태의 출고가 존재함 When: completeOutbound() 호출 Then: 출고 상태가 DELIVERED로
       * 변경되고 수령인 정보가 기록됨
       */
      @Test
      @DisplayName("출고를 완료 처리하고 정보를 반환한다")
      void completesAndReturnsOutboundShipmentInfo() {
        // given
        Long outboundShipmentId = 1L;
        var command = completeOutboundCommand();
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);
        // PENDING -> PICKING -> PACKING -> SHIPPED 상태 전환
        outboundShipment.startPicking(context.userId());
        outboundShipment.startPacking(context.userId());
        outboundShipment.ship("CJ대한통운", "1234567890", context.userId());

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));

        // when
        var result = outboundShipmentService.completeOutbound(outboundShipmentId, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("DELIVERED");
        assertThat(result.receivedBy()).isEqualTo(command.receivedBy());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고를 완료하면")
    class WithNonExistingOutbound {

      /**
       * 출고 완료 - 예외 케이스 (미존재 출고)
       *
       * <p>시나리오: 존재하지 않는 출고를 완료 처리하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 출고가 존재하지 않음 When: completeOutbound() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long outboundShipmentId = 999L;
        var command = completeOutboundCommand();
        ServiceContext context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    outboundShipmentService.completeOutbound(outboundShipmentId, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getShipmentTracking ====================

  @Nested
  @DisplayName("getShipmentTracking 메서드는")
  class GetShipmentTracking {

    @Nested
    @DisplayName("존재하는 출고의 배송 추적 정보를 조회하면")
    class WithExistingOutbound {

      /**
       * 배송 추적 정보 조회 - 정상 케이스
       *
       * <p>시나리오: 발송된 출고의 배송 추적 정보를 조회하는 상황
       *
       * <p>관점: 출고 정보에서 배송 추적 정보가 올바르게 추출되는지 검증
       *
       * <p>Given: ID가 1인 SHIPPED 상태의 출고가 존재함 When: getShipmentTracking() 호출 Then: 배송 추적 정보 반환
       */
      @Test
      @DisplayName("배송 추적 정보를 반환한다")
      void returnsShipmentTrackingInfo() {
        // given
        Long outboundShipmentId = 1L;
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);
        // PENDING -> PICKING -> PACKING -> SHIPPED 상태 전환
        outboundShipment.startPicking(context.userId());
        outboundShipment.startPacking(context.userId());
        outboundShipment.ship("CJ대한통운", "1234567890", context.userId());

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));

        // when
        var result = outboundShipmentService.getShipmentTracking(outboundShipmentId, context);

        // then
        assertThat(result.shipmentId()).isEqualTo(1L);
        assertThat(result.carrier()).isEqualTo("CJ대한통운");
        assertThat(result.trackingNumber()).isEqualTo("1234567890");
        assertThat(result.currentStatus()).isEqualTo("SHIPPED");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고의 배송 추적 정보를 조회하면")
    class WithNonExistingOutbound {

      /**
       * 배송 추적 정보 조회 - 예외 케이스 (미존재 출고)
       *
       * <p>시나리오: 존재하지 않는 출고의 배송 추적 정보를 조회하려는 상황
       *
       * <p>관점: 유효하지 않은 ID에 대한 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 999인 출고가 존재하지 않음 When: getShipmentTracking() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long outboundShipmentId = 999L;
        ServiceContext context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> outboundShipmentService.getShipmentTracking(outboundShipmentId, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
