package me.daejeong.andromeda.common.service.sales.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipment;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.dto.sales.SalesOrderSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.SalesOrderFixture;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.partner.CustomerRepository;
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

      /**
       * 판매 주문 단건 조회 - 정상
       *
       * <p>시나리오: 존재하는 ID로 판매 주문을 조회하면 해당 주문 정보를 반환한다.
       *
       * <p>관점: Repository에서 조회한 엔티티를 Info DTO로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 판매 주문이 존재함 When: getSalesOrder(1L) 호출 Then: 해당 주문 정보 반환
       */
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

      /**
       * 판매 주문 단건 조회 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 ID로 판매 주문을 조회하면 예외가 발생한다.
       *
       * <p>관점: 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: getSalesOrder(999L) 호출 Then: BusinessException 발생
       */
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

      /**
       * 판매 주문 생성 - 정상
       *
       * <p>시나리오: 유효한 커맨드로 판매 주문을 생성하면 주문이 저장되고 정보가 반환된다.
       *
       * <p>관점: Command DTO를 엔티티로 변환하고 저장 후 Info DTO로 반환하는지 검증
       *
       * <p>Given: 유효한 고객 ID를 가진 생성 커맨드 When: createSalesOrder() 호출 Then: 주문이 생성되고 정보가 반환됨
       */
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

      /**
       * 판매 주문 생성 - 예외 (존재하지 않는 고객)
       *
       * <p>시나리오: 존재하지 않는 고객 ID로 주문 생성을 시도하면 예외가 발생한다.
       *
       * <p>관점: 고객 검증 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: 존재하지 않는 고객 ID When: createSalesOrder() 호출 Then: BusinessException 발생
       */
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

      /**
       * 판매 주문 수정 - 정상
       *
       * <p>시나리오: PENDING 상태의 주문을 수정하면 변경 사항이 적용되고 수정된 정보가 반환된다.
       *
       * <p>관점: 수정 가능한 상태에서 엔티티 업데이트 후 Info DTO로 반환하는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태의 주문이 존재함 When: updateSalesOrder() 호출 Then: 주문 정보가 수정되고 반환됨
       */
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

      /**
       * 판매 주문 수정 - 예외 (존재하지 않는 주문)
       *
       * <p>시나리오: 존재하지 않는 주문 ID로 수정을 시도하면 예외가 발생한다.
       *
       * <p>관점: 주문 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: updateSalesOrder() 호출 Then: BusinessException 발생
       */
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
       * 판매 주문 수정 - 예외 (존재하지 않는 고객)
       *
       * <p>시나리오: 주문은 존재하지만 수정하려는 고객 ID가 존재하지 않으면 예외가 발생한다.
       *
       * <p>관점: 고객 검증 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: 주문은 존재하지만 수정할 고객 ID가 존재하지 않음 When: updateSalesOrder() 호출 Then: BusinessException
       * 발생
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

      /**
       * 판매 주문 삭제 - 정상
       *
       * <p>시나리오: PENDING 상태의 주문을 삭제하면 정상적으로 삭제된다.
       *
       * <p>관점: 삭제 가능한 상태에서 Repository의 delete 메서드가 호출되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태의 주문이 존재함 When: deleteSalesOrder() 호출 Then: 주문이 삭제됨
       */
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

      /**
       * 판매 주문 삭제 - 예외 (존재하지 않는 주문)
       *
       * <p>시나리오: 존재하지 않는 주문 ID로 삭제를 시도하면 예외가 발생한다.
       *
       * <p>관점: 주문 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: deleteSalesOrder() 호출 Then: BusinessException 발생
       */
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

      /**
       * 판매 주문 삭제 - 예외 (PENDING이 아닌 상태)
       *
       * <p>시나리오: PENDING이 아닌 상태의 주문을 삭제하려 하면 예외가 발생한다.
       *
       * <p>관점: 상태 검증 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: CONFIRMED 상태의 주문 When: deleteSalesOrder() 호출 Then: BusinessException 발생
       */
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

  // ==================== getSalesOrders ====================

  @Nested
  @DisplayName("getSalesOrders 메서드는")
  class GetSalesOrders {

    SalesOrderSearchCondition condition = SalesOrderFixture.emptyCondition();
    PageRequest page = defaultPage();

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 판매 주문 목록 조회 - 빈 결과
       *
       * <p>시나리오: 조건에 맞는 판매 주문 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 판매 주문 데이터가 없음 When: getSalesOrders(condition, page) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(salesOrderRepository.findAll()).willReturn(List.of());

        // when
        var result = salesOrderService.getSalesOrders(condition, page);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 판매 주문 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 판매 주문 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 판매 주문 데이터 2건 존재 When: getSalesOrders(condition, page) 호출 Then: 2건의 SalesOrderInfo
       * 목록 반환
       */
      @Test
      @DisplayName("주문 목록을 반환한다")
      void returnsSalesOrderList() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder1 = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder1, "id", 1L);
        var salesOrder2 = salesOrder(customer, "SO-2024-002");
        ReflectionTestUtils.setField(salesOrder2, "id", 2L);

        given(salesOrderRepository.findAll()).willReturn(List.of(salesOrder1, salesOrder2));

        // when
        var result = salesOrderService.getSalesOrders(condition, page);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
    }
  }

  // ==================== getOutboundShipments ====================

  @Nested
  @DisplayName("getOutboundShipments 메서드는")
  class GetOutboundShipments {

    Long salesOrderId = 1L;
    PageRequest page = defaultPage();

    @Nested
    @DisplayName("해당 주문에 대한 출고 내역이 없을 때")
    class WhenNoOutboundShipments {

      /**
       * 출고 목록 조회 - 빈 결과
       *
       * <p>시나리오: 해당 판매 주문에 대한 출고 내역이 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 판매 주문 ID 1에 대한 출고 내역 없음 When: getOutboundShipments(1L, page) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);

        given(salesOrderRepository.findById(salesOrderId)).willReturn(Optional.of(salesOrder));
        given(outboundShipmentRepository.findBySalesOrderId(salesOrderId)).willReturn(List.of());

        // when
        var result = salesOrderService.getOutboundShipments(salesOrderId, page);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("해당 주문에 대한 출고 내역이 있을 때")
    class WhenOutboundShipmentsExist {

      /**
       * 출고 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 해당 판매 주문에 대한 출고 내역이 있을 때 목록을 반환한다.
       *
       * <p>관점: 판매 주문별 출고 내역 필터링 검증
       *
       * <p>Given: 판매 주문 ID 1에 대한 출고 내역 1건 존재 When: getOutboundShipments(1L, page) 호출 Then: 1건의 출고
       * 내역 목록 반환
       */
      @Test
      @DisplayName("출고 목록을 반환한다")
      void returnsOutboundShipmentList() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);

        var outboundShipment =
            OutboundShipment.builder()
                .shipmentNumber("OS-001")
                .salesOrder(salesOrder)
                .customer(customer)
                .deliveryAddress("서울시 강남구")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        given(salesOrderRepository.findById(salesOrderId)).willReturn(Optional.of(salesOrder));
        given(outboundShipmentRepository.findBySalesOrderId(salesOrderId))
            .willReturn(List.of(outboundShipment));

        // when
        var result = salesOrderService.getOutboundShipments(salesOrderId, page);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).shipmentNumber()).isEqualTo("OS-001");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문의 출고 목록을 조회하려 할 때")
    class WhenSalesOrderNotFound {

      /**
       * 출고 목록 조회 - 예외 (주문 없음)
       *
       * <p>시나리오: 존재하지 않는 판매 주문의 출고 목록을 조회하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 판매 주문이 존재하지 않음 When: getOutboundShipments(999L, page) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.getOutboundShipments(999L, page))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== checkStock ====================

  @Nested
  @DisplayName("checkStock 메서드는")
  class CheckStock {

    @Nested
    @DisplayName("존재하는 주문 ID로 재고를 확인하면")
    class WithExistingId {

      /**
       * 재고 확인 - 정상
       *
       * <p>시나리오: 존재하는 주문 ID로 재고를 확인하면 재고 확인 정보를 반환한다.
       *
       * <p>관점: 주문 품목별 가용 재고 확인 기능 검증
       *
       * <p>Given: ID가 1인 판매 주문이 존재함 When: checkStock(1L) 호출 Then: 재고 확인 정보 반환
       */
      @Test
      @DisplayName("재고 확인 정보를 반환한다")
      void returnsStockCheckInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));

        // when
        var result = salesOrderService.checkStock(1L);

        // then
        assertThat(result).isNotNull();
        assertThat(result.allAvailable()).isTrue();
        assertThat(result.insufficientItemCount()).isEqualTo(0);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문 ID로 재고를 확인하면")
    class WithNonExistingId {

      /**
       * 재고 확인 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 ID로 재고 확인을 시도하면 예외가 발생한다.
       *
       * <p>관점: 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: checkStock(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.checkStock(999L))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== confirmSalesOrder ====================

  @Nested
  @DisplayName("confirmSalesOrder 메서드는")
  class ConfirmSalesOrder {

    @Nested
    @DisplayName("PENDING 상태 주문을 확정할 때")
    class WhenConfirmingPendingOrder {

      /**
       * 판매 주문 확정 - 정상
       *
       * <p>시나리오: PENDING 상태의 주문을 확정한다.
       *
       * <p>관점: 상태 전이 규칙 검증 (PENDING -> CONFIRMED)
       *
       * <p>Given: PENDING 상태인 판매 주문이 존재 When: confirmSalesOrder(id, command, context) 호출 Then: 주문
       * 상태가 CONFIRMED로 변경
       */
      @Test
      @DisplayName("주문이 확정된다")
      void confirmsSalesOrder() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);

        var command = confirmSalesOrderCommand();
        ServiceContext context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));

        // when
        var result = salesOrderService.confirmSalesOrder(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("CONFIRMED");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문을 확정하려 할 때")
    class WhenSalesOrderNotFound {

      /**
       * 판매 주문 확정 - 예외 (주문 없음)
       *
       * <p>시나리오: 존재하지 않는 주문을 확정하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: confirmSalesOrder(999L, command, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = confirmSalesOrderCommand();
        ServiceContext context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.confirmSalesOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== cancelSalesOrder ====================

  @Nested
  @DisplayName("cancelSalesOrder 메서드는")
  class CancelSalesOrder {

    @Nested
    @DisplayName("취소 가능한 상태의 주문을 취소할 때")
    class WhenCancellingCancellableOrder {

      /**
       * 판매 주문 취소 - 정상
       *
       * <p>시나리오: 취소 가능한 상태의 주문을 취소한다.
       *
       * <p>관점: 상태 전이 규칙 검증 -> CANCELLED
       *
       * <p>Given: 취소 가능한 상태인 판매 주문이 존재 When: cancelSalesOrder(id, command, context) 호출 Then: 주문 상태가
       * CANCELLED로 변경
       */
      @Test
      @DisplayName("주문이 취소된다")
      void cancelsSalesOrder() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);

        var command = cancelSalesOrderCommand();
        ServiceContext context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));

        // when
        var result = salesOrderService.cancelSalesOrder(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("CANCELLED");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문을 취소하려 할 때")
    class WhenSalesOrderNotFound {

      /**
       * 판매 주문 취소 - 예외 (주문 없음)
       *
       * <p>시나리오: 존재하지 않는 주문을 취소하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: cancelSalesOrder(999L, command, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = cancelSalesOrderCommand();
        ServiceContext context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderService.cancelSalesOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
