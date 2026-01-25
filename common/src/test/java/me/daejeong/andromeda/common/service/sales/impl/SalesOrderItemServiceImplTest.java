package me.daejeong.andromeda.common.service.sales.impl;

import static me.daejeong.andromeda.common.fixture.CustomerFixture.*;
import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.LotFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductUnitFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderAllocationFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.SalesOrderItemFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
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
       * 주문 품목 추가 - 정상
       *
       * <p>시나리오: 유효한 커맨드로 주문 품목을 추가하면 품목이 저장되고 정보가 반환된다.
       *
       * <p>관점: Command DTO를 엔티티로 변환하고 저장 후 Info DTO로 반환하는지 검증
       *
       * <p>Given: 유효한 주문 ID, 제품 ID, 단위를 가진 생성 커맨드 When: addSalesOrderItem() 호출 Then: 품목이 생성되고 정보가
       * 반환됨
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
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "EA"))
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

      /**
       * 주문 품목 추가 - 예외 (존재하지 않는 주문)
       *
       * <p>시나리오: 존재하지 않는 주문 ID로 품목 추가를 시도하면 예외가 발생한다.
       *
       * <p>관점: 주문 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: 존재하지 않는 주문 ID When: addSalesOrderItem() 호출 Then: BusinessException 발생
       */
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

      /**
       * 주문 품목 추가 - 예외 (존재하지 않는 제품)
       *
       * <p>시나리오: 존재하지 않는 제품 ID로 품목 추가를 시도하면 예외가 발생한다.
       *
       * <p>관점: 제품 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: 존재하지 않는 제품 ID When: addSalesOrderItem() 호출 Then: BusinessException 발생
       */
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

      /**
       * 주문 품목 추가 - 예외 (존재하지 않는 단위)
       *
       * <p>시나리오: 제품에 등록되지 않은 단위로 품목 추가를 시도하면 예외가 발생한다.
       *
       * <p>관점: 제품-단위 연결 검증 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: 제품에 등록되지 않은 단위 When: addSalesOrderItem() 호출 Then: BusinessException 발생
       */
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
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "EA"))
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

      /**
       * 주문 품목 수정 - 정상
       *
       * <p>시나리오: 존재하는 품목을 수정하면 변경 사항이 적용되고 수정된 정보가 반환된다.
       *
       * <p>관점: 수정 가능한 상태에서 엔티티 업데이트 후 Info DTO로 반환하는지 검증
       *
       * <p>Given: ID가 1인 주문 품목이 존재함 When: updateSalesOrderItem() 호출 Then: 품목 정보가 수정되고 반환됨
       */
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
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "EA"))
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

      /**
       * 주문 품목 수정 - 예외 (존재하지 않는 주문)
       *
       * <p>시나리오: 존재하지 않는 주문 ID로 품목 수정을 시도하면 예외가 발생한다.
       *
       * <p>관점: 주문 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: updateSalesOrderItem() 호출 Then: BusinessException 발생
       */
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

      /**
       * 주문 품목 수정 - 예외 (존재하지 않는 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 수정을 시도하면 예외가 발생한다.
       *
       * <p>관점: 품목 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: updateSalesOrderItem() 호출 Then: BusinessException 발생
       */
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

      /**
       * 주문 품목 삭제 - 정상
       *
       * <p>시나리오: PENDING 상태의 주문에서 품목을 삭제하면 정상적으로 삭제된다.
       *
       * <p>관점: 삭제 가능한 상태에서 Repository의 delete 메서드가 호출되는지 검증
       *
       * <p>Given: PENDING 상태의 주문에 품목이 존재함 When: deleteSalesOrderItem() 호출 Then: 품목이 삭제됨
       */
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

      /**
       * 주문 품목 삭제 - 예외 (존재하지 않는 주문)
       *
       * <p>시나리오: 존재하지 않는 주문 ID로 품목 삭제를 시도하면 예외가 발생한다.
       *
       * <p>관점: 주문 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: deleteSalesOrderItem() 호출 Then: BusinessException 발생
       */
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

      /**
       * 주문 품목 삭제 - 예외 (존재하지 않는 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 삭제를 시도하면 예외가 발생한다.
       *
       * <p>관점: 품목 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: deleteSalesOrderItem() 호출 Then: BusinessException 발생
       */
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

      /**
       * 주문 품목 삭제 - 예외 (PENDING이 아닌 상태)
       *
       * <p>시나리오: PENDING이 아닌 상태의 주문에서 품목을 삭제하려 하면 예외가 발생한다.
       *
       * <p>관점: 주문 상태 검증 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: CONFIRMED 상태의 주문 When: deleteSalesOrderItem() 호출 Then: BusinessException 발생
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

  // ==================== getSalesOrderItems ====================

  @Nested
  @DisplayName("getSalesOrderItems 메서드는")
  class GetSalesOrderItems {

    @Nested
    @DisplayName("주문에 품목이 존재하면")
    class WithExistingItems {

      /**
       * 주문 품목 목록 조회 - 정상 (품목 존재)
       *
       * <p>시나리오: 주문에 품목이 존재하면 품목 목록을 반환한다.
       *
       * <p>관점: Repository에서 조회한 품목 엔티티 목록을 Info DTO 목록으로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 주문에 품목이 존재함 When: getSalesOrderItems(1L) 호출 Then: 품목 목록 반환
       */
      @Test
      @DisplayName("품목 목록을 반환한다")
      void returnsSalesOrderItemList() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);

        given(salesOrderItemRepository.findBySalesOrderId(1L)).willReturn(List.of(salesOrderItem));

        // when
        var result = salesOrderItemService.getSalesOrderItems(1L);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).productId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("주문에 품목이 없으면")
    class WithNoItems {

      /**
       * 주문 품목 목록 조회 - 정상 (품목 없음)
       *
       * <p>시나리오: 주문에 품목이 없으면 빈 목록을 반환한다.
       *
       * <p>관점: 품목이 없는 경우 빈 리스트를 정상적으로 반환하는지 검증
       *
       * <p>Given: 품목이 없는 주문 When: getSalesOrderItems() 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(salesOrderItemRepository.findBySalesOrderId(1L)).willReturn(List.of());

        // when
        var result = salesOrderItemService.getSalesOrderItems(1L);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== getSalesOrderItemAllocations ====================

  @Nested
  @DisplayName("getSalesOrderItemAllocations 메서드는")
  class GetSalesOrderItemAllocations {

    @Nested
    @DisplayName("품목에 할당이 존재하면")
    class WithExistingAllocations {

      /**
       * 품목별 재고 할당 조회 - 정상 (할당 존재)
       *
       * <p>시나리오: 품목에 할당이 존재하면 할당 목록을 반환한다.
       *
       * <p>관점: Repository에서 조회한 할당 엔티티 목록을 Info DTO 목록으로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 품목에 할당이 존재함 When: getSalesOrderItemAllocations(1L, 1L) 호출 Then: 할당 목록 반환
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
        var result = salesOrderItemService.getSalesOrderItemAllocations(1L, 1L);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).salesOrderItemId()).isEqualTo(1L);
        assertThat(result.get(0).lotId()).isEqualTo(1L);
        assertThat(result.get(0).locationId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("품목에 할당이 없으면")
    class WithNoAllocations {

      /**
       * 품목별 재고 할당 조회 - 정상 (할당 없음)
       *
       * <p>시나리오: 품목에 할당이 없으면 빈 목록을 반환한다.
       *
       * <p>관점: 할당이 없는 경우 빈 리스트를 정상적으로 반환하는지 검증
       *
       * <p>Given: 할당이 없는 품목 When: getSalesOrderItemAllocations() 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(salesOrderAllocationRepository.findBySalesOrderItemId(1L)).willReturn(List.of());

        // when
        var result = salesOrderItemService.getSalesOrderItemAllocations(1L, 1L);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== reallocateSalesOrderItem ====================

  @Nested
  @DisplayName("reallocateSalesOrderItem 메서드는")
  class ReallocateSalesOrderItem {

    @Nested
    @DisplayName("존재하는 품목을 재할당하면")
    class WithExistingItem {

      /**
       * 품목 재고 재할당 - 정상
       *
       * <p>시나리오: 존재하는 품목의 재고를 재할당하면 품목 정보가 반환된다.
       *
       * <p>관점: 기존 할당 해제 후 새로운 FIFO 순서로 재할당하고 Info DTO로 반환하는지 검증
       *
       * <p>Given: ID가 1인 품목이 존재함 When: reallocateSalesOrderItem() 호출 Then: 재할당 후 품목 정보 반환
       */
      @Test
      @DisplayName("재할당 후 품목 정보를 반환한다")
      void reallocatesAndReturnsInfo() {
        // given
        var customer = customer();
        ReflectionTestUtils.setField(customer, "id", 1L);
        var salesOrder = salesOrder(customer);
        ReflectionTestUtils.setField(salesOrder, "id", 1L);
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var salesOrderItem = salesOrderItem(salesOrder, product);
        ReflectionTestUtils.setField(salesOrderItem, "id", 1L);
        var command = reallocateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(1L)).willReturn(Optional.of(salesOrderItem));

        // when
        var result = salesOrderItemService.reallocateSalesOrderItem(1L, 1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 주문의 품목을 재할당하면")
    class WithNonExistingOrder {

      /**
       * 품목 재고 재할당 - 예외 (존재하지 않는 주문)
       *
       * <p>시나리오: 존재하지 않는 주문 ID로 재할당을 시도하면 예외가 발생한다.
       *
       * <p>관점: 주문 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 주문이 존재하지 않음 When: reallocateSalesOrderItem() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = reallocateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> salesOrderItemService.reallocateSalesOrderItem(999L, 1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목을 재할당하면")
    class WithNonExistingItem {

      /**
       * 품목 재고 재할당 - 예외 (존재하지 않는 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 재할당을 시도하면 예외가 발생한다.
       *
       * <p>관점: 품목 조회 실패 시 적절한 예외를 던지는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: reallocateSalesOrderItem() 호출 Then: BusinessException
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
        var command = reallocateSalesOrderItemCommand();
        var context = adminContext();

        given(salesOrderRepository.findById(1L)).willReturn(Optional.of(salesOrder));
        given(salesOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> salesOrderItemService.reallocateSalesOrderItem(1L, 999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
