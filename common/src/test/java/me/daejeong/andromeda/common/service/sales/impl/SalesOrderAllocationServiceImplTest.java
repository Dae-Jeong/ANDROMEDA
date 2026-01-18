package me.daejeong.andromeda.common.service.sales.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.LotFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderAllocationFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderItemFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderAllocationRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("SalesOrderAllocationServiceImpl")
@ExtendWith(MockitoExtension.class)
class SalesOrderAllocationServiceImplTest {

  @InjectMocks private SalesOrderAllocationServiceImpl salesOrderAllocationService;

  @Mock private SalesOrderAllocationRepository salesOrderAllocationRepository;
  @Mock private SalesOrderItemRepository salesOrderItemRepository;
  @Mock private InventoryRepository inventoryRepository;

  // ==================== getAllocationsBySalesOrder ====================

  @Nested
  @DisplayName("getAllocationsBySalesOrder 메서드는")
  class GetAllocationsBySalesOrder {

    @Nested
    @DisplayName("주문에 할당이 존재하면")
    class WithExistingAllocations {

      /** Given: ID가 1인 주문에 할당이 존재함 When: getAllocationsBySalesOrder(1L) 호출 Then: 할당 목록 반환 */
      @Test
      @DisplayName("할당 목록을 반환한다")
      void returnsAllocationList() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var allocation = salesOrderAllocation(salesOrderItem, lot, location);
        ReflectionTestUtils.setField(allocation, "id", 1L);

        given(salesOrderAllocationRepository.findBySalesOrderIdOrderByFifo(1L))
            .willReturn(List.of(allocation));

        // when
        var result = salesOrderAllocationService.getAllocationsBySalesOrder(1L);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).lotId()).isEqualTo(1L);
        assertThat(result.get(0).locationId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("주문에 할당이 없으면")
    class WithNoAllocations {

      /** Given: 할당이 없는 주문 When: getAllocationsBySalesOrder() 호출 Then: 빈 목록 반환 */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(salesOrderAllocationRepository.findBySalesOrderIdOrderByFifo(1L))
            .willReturn(List.of());

        // when
        var result = salesOrderAllocationService.getAllocationsBySalesOrder(1L);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== getAllocationsBySalesOrderItem ====================

  @Nested
  @DisplayName("getAllocationsBySalesOrderItem 메서드는")
  class GetAllocationsBySalesOrderItem {

    @Nested
    @DisplayName("품목에 할당이 존재하면")
    class WithExistingAllocations {

      /** Given: ID가 1인 품목에 할당이 존재함 When: getAllocationsBySalesOrderItem(1L) 호출 Then: 할당 목록 반환 */
      @Test
      @DisplayName("할당 목록을 반환한다")
      void returnsAllocationList() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var allocation = salesOrderAllocation(salesOrderItem, lot, location);
        ReflectionTestUtils.setField(allocation, "id", 1L);

        given(salesOrderAllocationRepository.findBySalesOrderItemId(1L))
            .willReturn(List.of(allocation));

        // when
        var result = salesOrderAllocationService.getAllocationsBySalesOrderItem(1L);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).salesOrderItemId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("품목에 할당이 없으면")
    class WithNoAllocations {

      /** Given: 할당이 없는 품목 When: getAllocationsBySalesOrderItem() 호출 Then: 빈 목록 반환 */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(salesOrderAllocationRepository.findBySalesOrderItemId(1L)).willReturn(List.of());

        // when
        var result = salesOrderAllocationService.getAllocationsBySalesOrderItem(1L);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== 미구현 메서드들 ====================

  @Nested
  @DisplayName("allocateInventory 메서드는")
  class AllocateInventory {

    /**
     * Given: 주문 품목 ID와 컨텍스트가 주어짐 When: allocateInventory() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderItemId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> salesOrderAllocationService.allocateInventory(salesOrderItemId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deallocateInventory 메서드는")
  class DeallocateInventory {

    /**
     * Given: 주문 품목 ID와 컨텍스트가 주어짐 When: deallocateInventory() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderItemId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> salesOrderAllocationService.deallocateInventory(salesOrderItemId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("reallocate 메서드는")
  class Reallocate {

    /**
     * Given: 주문 품목 ID, 재할당 커맨드, 컨텍스트가 주어짐 When: reallocate() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var salesOrderItemId = 1L;
      var command = reallocateSalesOrderItemCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> salesOrderAllocationService.reallocate(salesOrderItemId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
