package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.OutboundShipmentFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.OutboundShipmentItem;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentItemRepository;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderItemRepository;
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

@DisplayName("OutboundShipmentItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class OutboundShipmentItemServiceImplTest {

  @InjectMocks private OutboundShipmentItemServiceImpl outboundShipmentItemService;

  @Mock private OutboundShipmentItemRepository outboundShipmentItemRepository;
  @Mock private OutboundShipmentRepository outboundShipmentRepository;
  @Mock private SalesOrderItemRepository salesOrderItemRepository;

  // ==================== getOutboundShipmentItems ====================

  @Nested
  @DisplayName("getOutboundShipmentItems 메서드는")
  class GetOutboundShipmentItems {

    @Nested
    @DisplayName("출고 품목 데이터가 없을 때")
    class WithNoData {

      /**
       * 출고 품목 목록 조회 - 빈 결과
       *
       * <p>시나리오: 출고에 등록된 품목이 없는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 데이터가 없을 때 빈 리스트를 반환하는지 검증
       *
       * <p>Given: 출고 ID 1에 등록된 품목이 없음 When: getOutboundShipmentItems(1L, context) 호출 Then: 빈 리스트 반환
       */
      @Test
      @DisplayName("빈 리스트를 반환한다")
      void returnsEmptyList() {
        // given
        Long shipmentId = 1L;
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        given(outboundShipmentRepository.findById(shipmentId))
            .willReturn(Optional.of(outboundShipment));
        given(outboundShipmentItemRepository.findByOutboundShipmentId(shipmentId))
            .willReturn(List.of());

        // when
        var result = outboundShipmentItemService.getOutboundShipmentItems(shipmentId, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("출고 품목 데이터가 있을 때")
    class WithData {

      /**
       * 출고 품목 목록 조회 - 결과 있음
       *
       * <p>시나리오: 출고에 등록된 품목이 존재하는 상태에서 목록 조회를 요청하는 상황
       *
       * <p>관점: 저장된 출고 품목 데이터가 올바르게 Info DTO로 변환되어 반환되는지 검증
       *
       * <p>Given: 출고 ID 1에 2개의 품목이 등록되어 있음 When: getOutboundShipmentItems(1L, context) 호출 Then: 2개의
       * 출고 품목 정보가 담긴 리스트 반환
       */
      @Test
      @DisplayName("출고 품목 목록을 반환한다")
      void returnsOutboundShipmentItemList() {
        // given
        Long shipmentId = 1L;
        ServiceContext context = adminContext();

        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        var product1 = product();
        ReflectionTestUtils.setField(product1, "id", 1L);
        var salesOrderItem1 = createSalesOrderItem(salesOrder, product1);
        ReflectionTestUtils.setField(salesOrderItem1, "id", 1L);
        var item1 = outboundShipmentItem(outboundShipment, salesOrderItem1, product1);
        ReflectionTestUtils.setField(item1, "id", 1L);

        var product2 = product();
        ReflectionTestUtils.setField(product2, "id", 2L);
        var salesOrderItem2 = createSalesOrderItem(salesOrder, product2);
        ReflectionTestUtils.setField(salesOrderItem2, "id", 2L);
        var item2 = outboundShipmentItem(outboundShipment, salesOrderItem2, product2);
        ReflectionTestUtils.setField(item2, "id", 2L);

        given(outboundShipmentRepository.findById(shipmentId))
            .willReturn(Optional.of(outboundShipment));
        given(outboundShipmentItemRepository.findByOutboundShipmentId(shipmentId))
            .willReturn(List.of(item1, item2));

        // when
        var result = outboundShipmentItemService.getOutboundShipmentItems(shipmentId, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).productId()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).productId()).isEqualTo(2L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고 ID로 조회하면")
    class WithNonExistingShipmentId {

      /**
       * 존재하지 않는 출고의 품목 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 출고 ID로 품목 목록을 조회하려는 상황
       *
       * <p>관점: 부모 엔티티 부재 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 출고 ID 999 When: getOutboundShipmentItems(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long shipmentId = 999L;
        ServiceContext context = adminContext();

        given(outboundShipmentRepository.findById(shipmentId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> outboundShipmentItemService.getOutboundShipmentItems(shipmentId, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== addOutboundShipmentItem ====================

  @Nested
  @DisplayName("addOutboundShipmentItem 메서드는")
  class AddOutboundShipmentItem {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 출고 품목 추가 - 정상 케이스
       *
       * <p>시나리오: 유효한 출고 ID와 판매 주문 품목 ID로 출고 품목을 추가하는 상황
       *
       * <p>관점: 출고 품목 엔티티 생성, 저장, Info DTO 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하는 출고 ID와 판매 주문 품목 ID를 가진 생성 커맨드 When: addOutboundShipmentItem() 호출 Then: 출고
       * 품목이 추가되고 정보가 반환됨
       */
      @Test
      @DisplayName("출고 품목을 추가하고 정보를 반환한다")
      void addsAndReturnsOutboundShipmentItemInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = createSalesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);

        var command = createOutboundShipmentItemCommand(1L, 1L);
        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));
        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));
        given(outboundShipmentItemRepository.save(any(OutboundShipmentItem.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, OutboundShipmentItem.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = outboundShipmentItemService.addOutboundShipmentItem(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.salesOrderItemId()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.notes()).isEqualTo(command.notes());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(OutboundShipmentItem.class);
        then(outboundShipmentItemRepository).should().save(captor.capture());
        var savedItem = captor.getValue();
        assertThat(savedItem.getOutboundShipment().getId()).isEqualTo(1L);
        assertThat(savedItem.getSalesOrderItem().getId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고 ID로 호출하면")
    class WithNonExistingShipmentId {

      /**
       * 존재하지 않는 출고에 품목 추가 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 출고 ID로 품목을 추가하려는 상황
       *
       * <p>관점: 부모 엔티티 부재 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 출고 ID 999 When: addOutboundShipmentItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createOutboundShipmentItemCommand(1L, 1L);
        var context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> outboundShipmentItemService.addOutboundShipmentItem(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateOutboundShipmentItem ====================

  @Nested
  @DisplayName("updateOutboundShipmentItem 메서드는")
  class UpdateOutboundShipmentItem {

    @Nested
    @DisplayName("존재하는 품목을 수정하면")
    class WithExistingItem {

      /**
       * 출고 품목 수정 - 정상 케이스
       *
       * <p>시나리오: 존재하는 출고 품목의 수량, 비고 등을 수정하는 상황
       *
       * <p>관점: 엔티티 필드 업데이트와 Info DTO 변환이 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 1인 출고 품목이 존재함 When: updateOutboundShipmentItem() 호출 Then: 출고 품목 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 출고 품목 정보를 반환한다")
      void updatesAndReturnsOutboundShipmentItemInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = createSalesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);

        var existingItem = outboundShipmentItem(outboundShipment, salesOrderItem, product);
        ReflectionTestUtils.setField(existingItem, "id", 1L);

        var command = updateOutboundShipmentItemCommand();
        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));
        given(outboundShipmentItemRepository.findById(1L)).willReturn(Optional.of(existingItem));

        // when
        var result =
            outboundShipmentItemService.updateOutboundShipmentItem(1L, 1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualTo(command.quantity());
        assertThat(result.notes()).isEqualTo(command.notes());
        assertThat(existingItem.getShippedQuantity()).isEqualTo(command.quantity());
        assertThat(existingItem.getNotes()).isEqualTo(command.notes());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고 ID로 호출하면")
    class WithNonExistingShipmentId {

      /**
       * 존재하지 않는 출고의 품목 수정 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 출고 ID로 품목을 수정하려는 상황
       *
       * <p>관점: 부모 엔티티 부재 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 출고 ID 999 When: updateOutboundShipmentItem() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateOutboundShipmentItemCommand();
        var context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    outboundShipmentItemService.updateOutboundShipmentItem(
                        999L, 1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목 ID로 호출하면")
    class WithNonExistingItemId {

      /**
       * 존재하지 않는 품목 수정 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 수정하려는 상황
       *
       * <p>관점: 대상 엔티티 부재 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 품목 ID 999 When: updateOutboundShipmentItem() 호출 Then: BusinessException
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
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        var command = updateOutboundShipmentItemCommand();
        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));
        given(outboundShipmentItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    outboundShipmentItemService.updateOutboundShipmentItem(
                        1L, 999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteOutboundShipmentItem ====================

  @Nested
  @DisplayName("deleteOutboundShipmentItem 메서드는")
  class DeleteOutboundShipmentItem {

    @Nested
    @DisplayName("존재하는 품목을 삭제하면")
    class WithExistingItem {

      /**
       * 출고 품목 삭제 - 정상 케이스
       *
       * <p>시나리오: 존재하는 출고 품목을 삭제하는 상황
       *
       * <p>관점: 출고 품목 엔티티 삭제가 올바르게 수행되는지 검증
       *
       * <p>Given: ID가 1인 출고 품목이 존재함 When: deleteOutboundShipmentItem() 호출 Then: 출고 품목이 삭제됨
       */
      @Test
      @DisplayName("출고 품목을 삭제한다")
      void deletesOutboundShipmentItem() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = createSalesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);

        var existingItem = outboundShipmentItem(outboundShipment, salesOrderItem, product);
        ReflectionTestUtils.setField(existingItem, "id", 1L);

        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));
        given(outboundShipmentItemRepository.findById(1L)).willReturn(Optional.of(existingItem));

        // when
        outboundShipmentItemService.deleteOutboundShipmentItem(1L, 1L, context);

        // then
        then(outboundShipmentItemRepository).should().delete(existingItem);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 출고 ID로 호출하면")
    class WithNonExistingShipmentId {

      /**
       * 존재하지 않는 출고의 품목 삭제 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 출고 ID로 품목을 삭제하려는 상황
       *
       * <p>관점: 부모 엔티티 부재 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 출고 ID 999 When: deleteOutboundShipmentItem() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(outboundShipmentRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> outboundShipmentItemService.deleteOutboundShipmentItem(999L, 1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목 ID로 호출하면")
    class WithNonExistingItemId {

      /**
       * 존재하지 않는 품목 삭제 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 삭제하려는 상황
       *
       * <p>관점: 대상 엔티티 부재 시 예외 처리가 올바르게 수행되는지 검증
       *
       * <p>Given: 존재하지 않는 품목 ID 999 When: deleteOutboundShipmentItem() 호출 Then: BusinessException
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
        var outboundShipment = outboundShipment(salesOrder, customer);
        ReflectionTestUtils.setField(outboundShipment, "id", 1L);

        var context = adminContext();

        given(outboundShipmentRepository.findById(1L)).willReturn(Optional.of(outboundShipment));
        given(outboundShipmentItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> outboundShipmentItemService.deleteOutboundShipmentItem(1L, 999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ========== Helper Methods ==========

  private SalesOrderItem createSalesOrderItem(
      me.daejeong.andromeda.common.domain.sales.SalesOrder salesOrder,
      me.daejeong.andromeda.common.domain.product.Product product) {
    return SalesOrderItem.builder()
        .salesOrder(salesOrder)
        .product(product)
        .quantity(new BigDecimal("10"))
        .unitSnapshot("EA")
        .conversionRateSnapshot(BigDecimal.ONE)
        .unitPrice(new BigDecimal("1000"))
        .notes("테스트 품목")
        .build();
  }
}
