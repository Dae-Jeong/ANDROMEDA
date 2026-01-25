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
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.exception.BusinessException;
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

      /**
       * 주문별 할당 목록 조회 - 정상 (할당 존재)
       *
       * <p>시나리오: 주문에 할당이 존재하면 FIFO 순서로 할당 목록을 반환한다.
       *
       * <p>관점: Repository에서 조회한 할당 엔티티 목록을 Info DTO 목록으로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 주문에 할당이 존재함 When: getAllocationsBySalesOrder(1L) 호출 Then: 할당 목록 반환
       */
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

      /**
       * 주문별 할당 목록 조회 - 정상 (할당 없음)
       *
       * <p>시나리오: 주문에 할당이 없으면 빈 목록을 반환한다.
       *
       * <p>관점: 할당이 없는 경우 빈 리스트를 정상적으로 반환하는지 검증
       *
       * <p>Given: 할당이 없는 주문 When: getAllocationsBySalesOrder() 호출 Then: 빈 목록 반환
       */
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

      /**
       * 품목별 할당 목록 조회 - 정상 (할당 존재)
       *
       * <p>시나리오: 품목에 할당이 존재하면 할당 목록을 반환한다.
       *
       * <p>관점: Repository에서 조회한 할당 엔티티 목록을 Info DTO 목록으로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 품목에 할당이 존재함 When: getAllocationsBySalesOrderItem(1L) 호출 Then: 할당 목록 반환
       */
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

      /**
       * 품목별 할당 목록 조회 - 정상 (할당 없음)
       *
       * <p>시나리오: 품목에 할당이 없으면 빈 목록을 반환한다.
       *
       * <p>관점: 할당이 없는 경우 빈 리스트를 정상적으로 반환하는지 검증
       *
       * <p>Given: 할당이 없는 품목 When: getAllocationsBySalesOrderItem() 호출 Then: 빈 목록 반환
       */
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

  // ==================== allocateInventory ====================

  @Nested
  @DisplayName("allocateInventory 메서드는")
  class AllocateInventory {

    @Nested
    @DisplayName("존재하는 품목에 재고를 할당하면")
    class WithExistingItem {

      /**
       * 재고 할당 - 정상
       *
       * <p>시나리오: 존재하는 품목에 재고를 할당하면 FIFO 순서로 할당된 목록을 반환한다.
       *
       * <p>관점: 가용 재고에서 FIFO 기준으로 Lot/Location을 선택하여 할당하고 Info DTO 목록으로 반환하는지 검증
       *
       * <p>Given: ID가 1인 품목이 존재함 When: allocateInventory() 호출 Then: 할당된 LOT 목록 반환
       */
      @Test
      @DisplayName("할당된 LOT 목록을 반환한다")
      void allocatesAndReturnsList() {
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
        var context = adminContext();

        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));
        given(salesOrderAllocationRepository.findBySalesOrderItemId(1L))
            .willReturn(List.of(allocation));

        // when
        var result = salesOrderAllocationService.allocateInventory(1L, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).salesOrderItemId()).isEqualTo(1L);
        assertThat(result.get(0).lotId()).isEqualTo(1L);
        assertThat(result.get(0).locationId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목에 재고를 할당하면")
    class WithNonExistingItem {

      /**
       * 재고 할당 - 예외 (존재하지 않는 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 재고 할당을 시도하면 예외가 발생한다.
       *
       * <p>관점: 품목 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: allocateInventory() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(salesOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderAllocationService.allocateInventory(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deallocateInventory ====================

  @Nested
  @DisplayName("deallocateInventory 메서드는")
  class DeallocateInventory {

    @Nested
    @DisplayName("존재하는 품목의 할당을 해제하면")
    class WithExistingItem {

      /**
       * 재고 할당 해제 - 정상
       *
       * <p>시나리오: 존재하는 품목의 재고 할당을 해제하면 할당이 삭제되고 가용 재고로 복원된다.
       *
       * <p>관점: 할당된 재고를 해제하고 Repository의 delete 메서드가 호출되는지 검증
       *
       * <p>Given: ID가 1인 품목에 할당이 존재함 When: deallocateInventory() 호출 Then: 할당 해제
       */
      @Test
      @DisplayName("할당을 해제한다")
      void deallocatesInventory() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        var context = adminContext();

        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));

        // when
        salesOrderAllocationService.deallocateInventory(1L, context);

        // then
        then(salesOrderAllocationRepository).should().deleteBySalesOrderItemId(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목의 할당을 해제하면")
    class WithNonExistingItem {

      /**
       * 재고 할당 해제 - 예외 (존재하지 않는 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 할당 해제를 시도하면 예외가 발생한다.
       *
       * <p>관점: 품목 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: deallocateInventory() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(salesOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderAllocationService.deallocateInventory(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== reallocate ====================

  @Nested
  @DisplayName("reallocate 메서드는")
  class Reallocate {

    @Nested
    @DisplayName("존재하는 품목을 재할당하면")
    class WithExistingItem {

      /**
       * 재고 재할당 - 정상
       *
       * <p>시나리오: 존재하는 품목의 재고를 재할당하면 기존 할당을 해제하고 FIFO 순서로 재할당한다.
       *
       * <p>관점: 기존 할당 해제 후 새로운 FIFO 순서로 재할당하고 Info DTO 목록으로 반환하는지 검증
       *
       * <p>Given: ID가 1인 품목이 존재함 When: reallocate() 호출 Then: 재할당된 LOT 목록 반환
       */
      @Test
      @DisplayName("재할당된 LOT 목록을 반환한다")
      void reallocatesAndReturnsList() {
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
        var command = reallocateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));
        given(salesOrderAllocationRepository.findBySalesOrderItemId(1L))
            .willReturn(List.of(allocation));

        // when
        var result = salesOrderAllocationService.reallocate(1L, command, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).salesOrderItemId()).isEqualTo(1L);
        assertThat(result.get(0).lotId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목을 재할당하면")
    class WithNonExistingItem {

      /**
       * 재고 재할당 - 예외 (존재하지 않는 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 재할당을 시도하면 예외가 발생한다.
       *
       * <p>관점: 품목 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: reallocate() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = reallocateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> salesOrderAllocationService.reallocate(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
