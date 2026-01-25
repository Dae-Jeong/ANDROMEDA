package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseOrderItemFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.ProductUnit;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrderItem;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderItemRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("PurchaseOrderItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseOrderItemServiceImplTest {

  @InjectMocks private PurchaseOrderItemServiceImpl purchaseOrderItemService;

  @Mock private PurchaseOrderItemRepository purchaseOrderItemRepository;
  @Mock private PurchaseOrderRepository purchaseOrderRepository;
  @Mock private ProductRepository productRepository;
  @Mock private ProductUnitRepository productUnitRepository;

  // ==================== getPurchaseOrderItems ====================

  @Nested
  @DisplayName("getPurchaseOrderItems 메서드는")
  class GetPurchaseOrderItems {

    @Nested
    @DisplayName("존재하는 발주서 ID로 조회하면")
    class WithExistingPurchaseOrderId {

      /**
       * 발주서 품목 목록 조회 - 정상
       *
       * <p>시나리오: 존재하는 발주서 ID로 품목 목록 조회
       *
       * <p>관점: 발주서에 연결된 품목들이 Info DTO 리스트로 정상 반환되는지 검증
       *
       * <p>Given: ID가 1인 발주서와 2개의 품목이 존재함 When: getPurchaseOrderItems(1L, context) 호출 Then: 품목 목록
       * 반환
       */
      @Test
      @DisplayName("품목 목록을 반환한다")
      void returnsPurchaseOrderItemList() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var item1 = purchaseOrderItem(purchaseOrder, product);
        ReflectionTestUtils.setField(item1, "id", 1L);
        var item2 =
            purchaseOrderItem(
                purchaseOrder, product, new BigDecimal("200"), new BigDecimal("2000"));
        ReflectionTestUtils.setField(item2, "id", 2L);

        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(purchaseOrderItemRepository.findByPurchaseOrderId(1L))
            .willReturn(List.of(item1, item2));

        // when
        var result = purchaseOrderItemService.getPurchaseOrderItems(1L, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서 ID로 조회하면")
    class WithNonExistingPurchaseOrderId {

      /**
       * 발주서 품목 목록 조회 - 예외 (발주서 없음)
       *
       * <p>시나리오: 존재하지 않는 발주서 ID로 품목 목록 조회 시도
       *
       * <p>관점: 존재하지 않는 발주서 참조 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: getPurchaseOrderItems(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderItemService.getPurchaseOrderItems(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== addPurchaseOrderItem ====================

  @Nested
  @DisplayName("addPurchaseOrderItem 메서드는")
  class AddPurchaseOrderItem {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 발주서 품목 추가 - 정상
       *
       * <p>시나리오: 유효한 발주서, 제품, 단위로 품목 추가 요청
       *
       * <p>관점: 품목 엔티티가 정상 생성되고 저장되며, Info DTO로 변환되어 반환되는지 검증
       *
       * <p>Given: 존재하는 발주서, 제품, 단위 When: addPurchaseOrderItem() 호출 Then: 품목이 추가되고 정보가 반환됨
       */
      @Test
      @DisplayName("품목을 추가하고 정보를 반환한다")
      void addsAndReturnsPurchaseOrderItemInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var productUnit =
            ProductUnit.builder().product(product).conversionRate(BigDecimal.ONE).build();
        ReflectionTestUtils.setField(productUnit, "id", 1L);

        var command = createPurchaseOrderItemCommand(1L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "EA"))
            .willReturn(Optional.of(productUnit));
        given(purchaseOrderItemRepository.save(any(PurchaseOrderItem.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, PurchaseOrderItem.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = purchaseOrderItemService.addPurchaseOrderItem(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(new BigDecimal("100"));
        assertThat(result.unitPrice()).isEqualByComparingTo(new BigDecimal("1000"));

        // verify save was called
        var captor = ArgumentCaptor.forClass(PurchaseOrderItem.class);
        then(purchaseOrderItemRepository).should().save(captor.capture());
        var savedItem = captor.getValue();
        assertThat(savedItem.getPurchaseOrder().getId()).isEqualTo(1L);
        assertThat(savedItem.getProduct().getId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서 ID로 호출하면")
    class WithNonExistingPurchaseOrderId {

      /**
       * 발주서 품목 추가 - 예외 (발주서 없음)
       *
       * <p>시나리오: 존재하지 않는 발주서 ID로 품목 추가 시도
       *
       * <p>관점: 유효하지 않은 발주서 참조 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: 존재하지 않는 발주서 ID 999 When: addPurchaseOrderItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createPurchaseOrderItemCommand(1L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> purchaseOrderItemService.addPurchaseOrderItem(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 제품 ID로 호출하면")
    class WithNonExistingProductId {

      /**
       * 발주서 품목 추가 - 예외 (제품 없음)
       *
       * <p>시나리오: 존재하지 않는 제품 ID로 품목 추가 시도
       *
       * <p>관점: 유효하지 않은 제품 참조 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: 존재하지 않는 제품 ID 999 When: addPurchaseOrderItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var command = createPurchaseOrderItemCommand(999L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> purchaseOrderItemService.addPurchaseOrderItem(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updatePurchaseOrderItem ====================

  @Nested
  @DisplayName("updatePurchaseOrderItem 메서드는")
  class UpdatePurchaseOrderItem {

    @Nested
    @DisplayName("존재하는 품목을 수정하면")
    class WithExistingItem {

      /**
       * 발주서 품목 수정 - 정상
       *
       * <p>시나리오: 존재하는 발주서와 품목 정보 수정 요청
       *
       * <p>관점: 품목 엔티티가 정상적으로 업데이트되고 Info DTO로 반환되는지 검증
       *
       * <p>Given: ID가 1인 발주서와 품목이 존재함 When: updatePurchaseOrderItem() 호출 Then: 품목 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 품목 정보를 반환한다")
      void updatesAndReturnsPurchaseOrderItemInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var item = purchaseOrderItem(purchaseOrder, product);
        ReflectionTestUtils.setField(item, "id", 1L);

        var productUnit =
            ProductUnit.builder().product(product).conversionRate(BigDecimal.ONE).build();
        ReflectionTestUtils.setField(productUnit, "id", 1L);

        var command = updatePurchaseOrderItemCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(purchaseOrderItemRepository.findById(1L)).willReturn(Optional.of(item));
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "EA"))
            .willReturn(Optional.of(productUnit));

        // when
        var result = purchaseOrderItemService.updatePurchaseOrderItem(1L, 1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(new BigDecimal("200"));
        assertThat(result.unitPrice()).isEqualByComparingTo(new BigDecimal("1500"));
        assertThat(result.notes()).isEqualTo("수정된 품목");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목을 수정하면")
    class WithNonExistingItem {

      /**
       * 발주서 품목 수정 - 예외 (품목 없음)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 수정 시도
       *
       * <p>관점: 존재하지 않는 품목 수정 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: updatePurchaseOrderItem() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var command = updatePurchaseOrderItemCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(purchaseOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> purchaseOrderItemService.updatePurchaseOrderItem(1L, 999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deletePurchaseOrderItem ====================

  @Nested
  @DisplayName("deletePurchaseOrderItem 메서드는")
  class DeletePurchaseOrderItem {

    @Nested
    @DisplayName("존재하는 품목을 삭제하면")
    class WithExistingItem {

      /**
       * 발주서 품목 삭제 - 정상
       *
       * <p>시나리오: 존재하는 발주서의 품목 삭제 요청
       *
       * <p>관점: 품목 엔티티가 정상적으로 삭제되는지 검증 (물리적 삭제)
       *
       * <p>Given: ID가 1인 발주서와 품목이 존재함 When: deletePurchaseOrderItem() 호출 Then: 품목이 삭제됨
       */
      @Test
      @DisplayName("품목을 삭제한다")
      void deletesThePurchaseOrderItem() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var item = purchaseOrderItem(purchaseOrder, product);
        ReflectionTestUtils.setField(item, "id", 1L);

        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(purchaseOrderItemRepository.findById(1L)).willReturn(Optional.of(item));

        // when
        purchaseOrderItemService.deletePurchaseOrderItem(1L, 1L, context);

        // then
        then(purchaseOrderItemRepository).should().delete(item);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목을 삭제하면")
    class WithNonExistingItem {

      /**
       * 발주서 품목 삭제 - 예외 (품목 없음)
       *
       * <p>시나리오: 존재하지 않는 품목 삭제 시도
       *
       * <p>관점: 존재하지 않는 품목 삭제 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 품목이 존재하지 않음 When: deletePurchaseOrderItem() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(purchaseOrderItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> purchaseOrderItemService.deletePurchaseOrderItem(1L, 999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
