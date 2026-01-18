package me.daejeong.andromeda.common.service.sales.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductUnitFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderItemFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderAllocationRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderItemRepository;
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

@DisplayName("SalesOrderItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class SalesOrderItemServiceImplTest {

  @InjectMocks private SalesOrderItemServiceImpl salesOrderItemService;

  @Mock private SalesOrderItemRepository salesOrderItemRepository;
  @Mock private SalesOrderRepository salesOrderRepository;
  @Mock private SalesOrderAllocationRepository salesOrderAllocationRepository;
  @Mock private ProductRepository productRepository;
  @Mock private ProductUnitRepository productUnitRepository;

  // ==================== addSalesOrderItem ====================

  @Nested
  @DisplayName("addSalesOrderItem 메서드는")
  class AddSalesOrderItem {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * Given: 유효한 주문 ID, 제품 ID, 단위를 가진 생성 커맨드 When: addSalesOrderItem() 호출 Then: 품목이 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("품목을 추가하고 정보를 반환한다")
      void addsAndReturnsSalesOrderItemInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var unit = eaUnit();
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var productUnit = productUnit(product, unit);
        var command = createSalesOrderItemCommand(1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(productUnitRepository.findByProductIdAndUnitCode(1L, "EA"))
            .willReturn(Optional.of(productUnit));
        given(salesOrderItemRepository.save(any(SalesOrderItem.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, SalesOrderItem.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = salesOrderItemService.addSalesOrderItem(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(command.quantity());
        assertThat(result.unitSnapshot()).isEqualTo("EA");
        assertThat(result.unitPrice()).isEqualByComparingTo(command.unitPrice());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(SalesOrderItem.class);
        then(salesOrderItemRepository).should().save(captor.capture());
        var savedItem = captor.getValue();
        assertThat(savedItem.getSalesOrder()).isEqualTo(salesOrder);
        assertThat(savedItem.getProduct()).isEqualTo(product);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문 ID로 호출하면")
    class WithNonExistingOrderId {

      /** Given: 존재하지 않는 주문 ID When: addSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createSalesOrderItemCommand(1L);
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderItemService.addSalesOrderItem(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 제품 ID로 호출하면")
    class WithNonExistingProductId {

      /** Given: 존재하지 않는 제품 ID When: addSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var command = createSalesOrderItemCommand(999L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderItemService.addSalesOrderItem(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 단위로 호출하면")
    class WithNonExistingUnit {

      /** Given: 제품에 등록되지 않은 단위 When: addSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createSalesOrderItemCommand(1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(productUnitRepository.findByProductIdAndUnitCode(1L, "EA"))
            .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderItemService.addSalesOrderItem(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateSalesOrderItem ====================

  @Nested
  @DisplayName("updateSalesOrderItem 메서드는")
  class UpdateSalesOrderItem {

    @Nested
    @DisplayName("존재하는 품목을 수정하면")
    class WithExistingItem {

      /** Given: ID가 1인 주문 품목이 존재함 When: updateSalesOrderItem() 호출 Then: 품목 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 품목 정보를 반환한다")
      void updatesAndReturnsSalesOrderItemInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var unit = eaUnit();
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var productUnit = productUnit(product, unit);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        var command = updateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));
        given(productUnitRepository.findByProductIdAndUnitCode(1L, "EA"))
            .willReturn(Optional.of(productUnit));

        // when
        var result = salesOrderItemService.updateSalesOrderItem(1L, 1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(command.quantity());
        assertThat(result.unitPrice()).isEqualByComparingTo(command.unitPrice());
        assertThat(result.notes()).isEqualTo(command.notes());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문을 수정하면")
    class WithNonExistingOrder {

      /** Given: ID가 999인 주문이 존재하지 않음 When: updateSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> salesOrderItemService.updateSalesOrderItem(999L, 1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목을 수정하면")
    class WithNonExistingItem {

      /** Given: ID가 999인 품목이 존재하지 않음 When: updateSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var command = updateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> salesOrderItemService.updateSalesOrderItem(1L, 999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteSalesOrderItem ====================

  @Nested
  @DisplayName("deleteSalesOrderItem 메서드는")
  class DeleteSalesOrderItem {

    @Nested
    @DisplayName("존재하는 PENDING 주문의 품목을 삭제하면")
    class WithExistingPendingOrderItem {

      /** Given: PENDING 상태의 주문에 품목이 존재함 When: deleteSalesOrderItem() 호출 Then: 품목이 삭제됨 */
      @Test
      @DisplayName("품목을 삭제한다")
      void deletesItem() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        salesOrder.addItem(salesOrderItem);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));

        // when
        salesOrderItemService.deleteSalesOrderItem(1L, 1L, context);

        // then
        then(salesOrderItemRepository).should().delete(salesOrderItem);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문에서 삭제하면")
    class WithNonExistingOrder {

      /** Given: ID가 999인 주문이 존재하지 않음 When: deleteSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderItemService.deleteSalesOrderItem(999L, 1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목을 삭제하면")
    class WithNonExistingItem {

      /** Given: ID가 999인 품목이 존재하지 않음 When: deleteSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderItemService.deleteSalesOrderItem(1L, 999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("PENDING이 아닌 주문의 품목을 삭제하면")
    class WithNonPendingOrder {

      /** Given: CONFIRMED 상태의 주문 When: deleteSalesOrderItem() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        salesOrder.confirm(1L); // CONFIRMED 상태로 변경
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));

        // when & then
        assertThatThrownBy(() -> salesOrderItemService.deleteSalesOrderItem(1L, 1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== 미구현 메서드들 ====================

  @Nested
  @DisplayName("getSalesOrderItems 메서드는")
  class GetSalesOrderItems {

    /**
     * Given: 판매 주문 ID가 주어짐 When: getSalesOrderItems() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;

      // when & then
      assertThatThrownBy(() -> salesOrderItemService.getSalesOrderItems(salesOrderId))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getSalesOrderItemAllocations 메서드는")
  class GetSalesOrderItemAllocations {

    /**
     * Given: 판매 주문 ID와 품목 ID가 주어짐 When: getSalesOrderItemAllocations() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var itemId = 1L;

      // when & then
      assertThatThrownBy(
              () -> salesOrderItemService.getSalesOrderItemAllocations(salesOrderId, itemId))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("reallocateSalesOrderItem 메서드는")
  class ReallocateSalesOrderItem {

    /**
     * Given: 판매 주문 ID, 품목 ID, 재할당 커맨드가 주어짐 When: reallocateSalesOrderItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderId = 1L;
      var itemId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  salesOrderItemService.reallocateSalesOrderItem(
                      salesOrderId, itemId, null, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
