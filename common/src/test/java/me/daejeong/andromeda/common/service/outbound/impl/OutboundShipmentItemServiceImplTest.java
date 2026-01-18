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

    /**
     * Given: 출고 ID와 컨텍스트가 주어짐 When: getOutboundShipmentItems() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long shipmentId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentItemService.getOutboundShipmentItems(shipmentId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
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
       * Given: 존재하는 출고 ID와 판매 주문 품목 ID를 가진 생성 커맨드 When: addOutboundShipmentItem() 호출 Then: 출고 품목이
       * 추가되고 정보가 반환됨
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

      /** Given: 존재하지 않는 출고 ID 999 When: addOutboundShipmentItem() 호출 Then: BusinessException 발생 */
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

      /** Given: ID가 1인 출고 품목이 존재함 When: updateOutboundShipmentItem() 호출 Then: 출고 품목 정보가 수정되고 반환됨 */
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
       * Given: 존재하지 않는 출고 ID 999 When: updateOutboundShipmentItem() 호출 Then: BusinessException 발생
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
       * Given: 존재하지 않는 품목 ID 999 When: updateOutboundShipmentItem() 호출 Then: BusinessException 발생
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

      /** Given: ID가 1인 출고 품목이 존재함 When: deleteOutboundShipmentItem() 호출 Then: 출고 품목이 삭제됨 */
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
       * Given: 존재하지 않는 출고 ID 999 When: deleteOutboundShipmentItem() 호출 Then: BusinessException 발생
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
       * Given: 존재하지 않는 품목 ID 999 When: deleteOutboundShipmentItem() 호출 Then: BusinessException 발생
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
