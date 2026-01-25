package me.daejeong.andromeda.common.service.inbound.impl;

import static me.daejeong.andromeda.common.fixture.InboundReceiptFixture.*;
import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inbound.InboundReceiptItem;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptItemRepository;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("InboundReceiptItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class InboundReceiptItemServiceImplTest {

  @InjectMocks private InboundReceiptItemServiceImpl inboundReceiptItemService;

  @Mock private InboundReceiptItemRepository inboundReceiptItemRepository;
  @Mock private InboundReceiptRepository inboundReceiptRepository;
  @Mock private ProductRepository productRepository;
  @Mock private LocationRepository locationRepository;

  // ==================== getInboundReceiptItems ====================

  @Nested
  @DisplayName("getInboundReceiptItems 메서드는")
  class GetInboundReceiptItems {

    @Nested
    @DisplayName("품목이 없는 입고 접수를 조회하면")
    class WithEmptyItems {

      /**
       * 입고 품목 목록 조회 - 빈 결과
       *
       * <p>시나리오: 존재하는 입고 접수에 아직 품목이 등록되지 않은 경우
       *
       * <p>관점: 빈 목록이 정상적으로 반환되는지 검증
       *
       * <p>Given: 입고 접수가 존재하지만 품목이 없음 When: getInboundReceiptItems() 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        Long receiptId = 1L;
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", receiptId);

        given(inboundReceiptRepository.findById(receiptId)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findByInboundReceiptId(receiptId)).willReturn(List.of());

        // when
        var result = inboundReceiptItemService.getInboundReceiptItems(receiptId, adminContext());

        // then
        assertThat(result).isEmpty();
        then(inboundReceiptRepository).should().findById(receiptId);
        then(inboundReceiptItemRepository).should().findByInboundReceiptId(receiptId);
      }
    }

    @Nested
    @DisplayName("품목이 있는 입고 접수를 조회하면")
    class WithExistingItems {

      /**
       * 입고 품목 목록 조회 - 결과 있음
       *
       * <p>시나리오: 존재하는 입고 접수에 여러 품목이 등록된 경우
       *
       * <p>관점: 등록된 품목 목록이 올바르게 반환되는지 검증
       *
       * <p>Given: 입고 접수에 2개의 품목이 존재함 When: getInboundReceiptItems() 호출 Then: 2개의 품목 정보가 담긴 목록 반환
       */
      @Test
      @DisplayName("품목 목록을 반환한다")
      void returnsItemList() {
        // given
        Long receiptId = 1L;
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", receiptId);

        var product1 = product();
        ReflectionTestUtils.setField(product1, "id", 1L);
        var product2 = product();
        ReflectionTestUtils.setField(product2, "id", 2L);

        var item1 = inboundReceiptItem(inboundReceipt, product1);
        ReflectionTestUtils.setField(item1, "id", 1L);
        var item2 = inboundReceiptItem(inboundReceipt, product2);
        ReflectionTestUtils.setField(item2, "id", 2L);

        given(inboundReceiptRepository.findById(receiptId)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findByInboundReceiptId(receiptId))
            .willReturn(List.of(item1, item2));

        // when
        var result = inboundReceiptItemService.getInboundReceiptItems(receiptId, adminContext());

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).productId()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).productId()).isEqualTo(2L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 접수 ID로 조회하면")
    class WithNonExistingReceipt {

      /**
       * 입고 품목 목록 조회 - 예외 (미존재 입고 접수)
       *
       * <p>시나리오: 존재하지 않는 입고 접수 ID로 품목 목록 조회 시도
       *
       * <p>관점: 부모 리소스(입고 접수)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하지 않는 입고 접수 ID When: getInboundReceiptItems() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long receiptId = 999L;

        given(inboundReceiptRepository.findById(receiptId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptItemService.getInboundReceiptItems(receiptId, adminContext()))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== addInboundReceiptItem ====================

  @Nested
  @DisplayName("addInboundReceiptItem 메서드는")
  class AddInboundReceiptItem {

    @Nested
    @DisplayName("유효한 입고 접수와 제품으로 호출하면")
    class WithValidReceiptAndProduct {

      /**
       * 입고 품목 추가 - 정상
       *
       * <p>시나리오: 유효한 입고 접수와 제품으로 새 품목 추가
       *
       * <p>관점: 생성된 품목의 ID, 제품ID, 입고수량이 올바르게 설정되고, 입고 접수 및 제품과의 연관관계가 정상적으로 맺어지는지 검증
       *
       * <p>Given: 존재하는 PENDING 상태의 입고 접수와 제품 When: addInboundReceiptItem() 호출 Then: 입고 품목이 생성되고 정보가
       * 반환됨
       */
      @Test
      @DisplayName("입고 품목을 생성하고 정보를 반환한다")
      void createsAndReturnsInboundReceiptItemInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var command = createInboundReceiptItemCommand(1L);
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));
        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(inboundReceiptItemRepository.save(any(InboundReceiptItem.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, InboundReceiptItem.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = inboundReceiptItemService.addInboundReceiptItem(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.receivedQuantity()).isEqualByComparingTo(BigDecimal.valueOf(100));

        // verify save was called
        var captor = ArgumentCaptor.forClass(InboundReceiptItem.class);
        then(inboundReceiptItemRepository).should().save(captor.capture());
        var savedItem = captor.getValue();
        assertThat(savedItem.getInboundReceipt()).isEqualTo(inboundReceipt);
        assertThat(savedItem.getProduct()).isEqualTo(product);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 접수 ID로 호출하면")
    class WithNonExistingReceipt {

      /**
       * 입고 품목 추가 - 예외 (미존재 입고 접수)
       *
       * <p>시나리오: 존재하지 않는 입고 접수 ID로 품목 추가 시도
       *
       * <p>관점: 부모 리소스(입고 접수)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하지 않는 입고 접수 ID When: addInboundReceiptItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createInboundReceiptItemCommand(1L);
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptItemService.addInboundReceiptItem(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 제품 ID로 호출하면")
    class WithNonExistingProduct {

      /**
       * 입고 품목 추가 - 예외 (미존재 제품)
       *
       * <p>시나리오: 존재하지 않는 제품 ID로 품목 추가 시도
       *
       * <p>관점: 필수 연관 엔티티(제품)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하는 입고 접수, 존재하지 않는 제품 ID When: addInboundReceiptItem() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        var command = createInboundReceiptItemCommand(999L);
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));
        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptItemService.addInboundReceiptItem(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateInboundReceiptItem ====================

  @Nested
  @DisplayName("updateInboundReceiptItem 메서드는")
  class UpdateInboundReceiptItem {

    @Nested
    @DisplayName("존재하는 입고 품목을 수정하면")
    class WithExistingItem {

      /**
       * 입고 품목 수정 - 정상
       *
       * <p>시나리오: 존재하는 입고 품목 정보 수정
       *
       * <p>관점: 수정 가능한 필드(입고수량, 단위, 비고)가 올바르게 업데이트되는지 검증
       *
       * <p>Given: ID가 1인 입고 품목이 존재함 When: updateInboundReceiptItem() 호출 Then: 입고 품목 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 입고 품목 정보를 반환한다")
      void updatesAndReturnsInboundReceiptItemInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var item = inboundReceiptItem(inboundReceipt, product);
        ReflectionTestUtils.setField(item, "id", 1L);

        var command = updateInboundReceiptItemCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findById(1L)).willReturn(Optional.of(item));

        // when
        var result = inboundReceiptItemService.updateInboundReceiptItem(1L, 1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.receivedQuantity()).isEqualByComparingTo(command.receivedQuantity());
        assertThat(result.unitSnapshot()).isEqualTo(command.unit());
        assertThat(result.notes()).isEqualTo(command.notes());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 접수 ID로 호출하면")
    class WithNonExistingReceipt {

      /**
       * 입고 품목 수정 - 예외 (미존재 입고 접수)
       *
       * <p>시나리오: 존재하지 않는 입고 접수 ID로 품목 수정 시도
       *
       * <p>관점: 부모 리소스(입고 접수)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하지 않는 입고 접수 ID When: updateInboundReceiptItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateInboundReceiptItemCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    inboundReceiptItemService.updateInboundReceiptItem(999L, 1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 품목 ID로 호출하면")
    class WithNonExistingItem {

      /**
       * 입고 품목 수정 - 예외 (미존재 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 수정 시도
       *
       * <p>관점: 존재하지 않는 리소스 수정 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하는 입고 접수, 존재하지 않는 품목 ID When: updateInboundReceiptItem() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        var command = updateInboundReceiptItemCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    inboundReceiptItemService.updateInboundReceiptItem(1L, 999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteInboundReceiptItem ====================

  @Nested
  @DisplayName("deleteInboundReceiptItem 메서드는")
  class DeleteInboundReceiptItem {

    @Nested
    @DisplayName("존재하는 입고 품목을 삭제하면")
    class WithExistingItem {

      /**
       * 입고 품목 삭제 - 정상
       *
       * <p>시나리오: 존재하는 입고 품목 삭제
       *
       * <p>관점: 품목이 물리 삭제되는지 검증 (입고 접수와 달리 품목은 물리 삭제)
       *
       * <p>Given: ID가 1인 입고 품목이 존재함 When: deleteInboundReceiptItem() 호출 Then: 입고 품목이 삭제됨
       */
      @Test
      @DisplayName("입고 품목을 삭제한다")
      void deletesInboundReceiptItem() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var item = inboundReceiptItem(inboundReceipt, product);
        ReflectionTestUtils.setField(item, "id", 1L);

        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findById(1L)).willReturn(Optional.of(item));

        // when
        inboundReceiptItemService.deleteInboundReceiptItem(1L, 1L, context);

        // then
        then(inboundReceiptItemRepository).should().delete(item);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 접수 ID로 호출하면")
    class WithNonExistingReceipt {

      /**
       * 입고 품목 삭제 - 예외 (미존재 입고 접수)
       *
       * <p>시나리오: 존재하지 않는 입고 접수 ID로 품목 삭제 시도
       *
       * <p>관점: 부모 리소스(입고 접수)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하지 않는 입고 접수 ID When: deleteInboundReceiptItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptItemService.deleteInboundReceiptItem(999L, 1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 품목 ID로 호출하면")
    class WithNonExistingItem {

      /**
       * 입고 품목 삭제 - 예외 (미존재 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 삭제 시도
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하는 입고 접수, 존재하지 않는 품목 ID When: deleteInboundReceiptItem() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptItemService.deleteInboundReceiptItem(1L, 999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== inspectInboundReceiptItem ====================

  @Nested
  @DisplayName("inspectInboundReceiptItem 메서드는")
  class InspectInboundReceiptItem {

    @Nested
    @DisplayName("유효한 검수 정보로 호출하면")
    class WithValidInspection {

      /**
       * 입고 품목 검수 - 정상
       *
       * <p>시나리오: 입고 품목에 대해 양품/불량 수량을 입력하여 검수 수행
       *
       * <p>관점: 검수 수량이 올바르게 설정되고, 양품 수량이 기본 단위 수량으로 반영되는지 검증
       *
       * <p>Given: 존재하는 입고 접수와 품목, 유효한 검수 정보 When: inspectInboundReceiptItem() 호출 Then: 검수된 품목 정보가
       * 반환됨
       */
      @Test
      @DisplayName("검수된 품목 정보를 반환한다")
      void returnsInspectedItemInfo() {
        // given
        Long receiptId = 1L;
        Long itemId = 1L;
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", receiptId);

        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);

        var item = inboundReceiptItem(inboundReceipt, product);
        ReflectionTestUtils.setField(item, "id", itemId);

        // 검수 커맨드: 수령 수량 100, 양품 90, 불량 10 (conversionRate 1.0 기준)
        var command =
            inspectInboundReceiptItemCommand(
                itemId, BigDecimal.valueOf(90), BigDecimal.valueOf(10));

        given(inboundReceiptRepository.findById(receiptId)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findById(itemId)).willReturn(Optional.of(item));
        given(locationRepository.findById(command.locationId()))
            .willReturn(Optional.of(location(warehouse())));

        // when
        var result =
            inboundReceiptItemService.inspectInboundReceiptItem(
                receiptId, itemId, command, adminContext());

        // then
        assertThat(result.id()).isEqualTo(itemId);
        assertThat(result.acceptedQuantity()).isEqualByComparingTo(BigDecimal.valueOf(90));
        assertThat(result.rejectedQuantity()).isEqualByComparingTo(BigDecimal.valueOf(10));
        assertThat(result.baseQuantity()).isEqualByComparingTo(BigDecimal.valueOf(90)); // 양품만 재고 반영
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 접수 ID로 호출하면")
    class WithNonExistingReceipt {

      /**
       * 입고 품목 검수 - 예외 (미존재 입고 접수)
       *
       * <p>시나리오: 존재하지 않는 입고 접수 ID로 검수 시도
       *
       * <p>관점: 부모 리소스(입고 접수)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하지 않는 입고 접수 ID When: inspectInboundReceiptItem() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long receiptId = 999L;
        Long itemId = 1L;
        var command =
            inspectInboundReceiptItemCommand(itemId, BigDecimal.valueOf(100), BigDecimal.ZERO);

        given(inboundReceiptRepository.findById(receiptId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    inboundReceiptItemService.inspectInboundReceiptItem(
                        receiptId, itemId, command, adminContext()))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 품목 ID로 호출하면")
    class WithNonExistingItem {

      /**
       * 입고 품목 검수 - 예외 (미존재 품목)
       *
       * <p>시나리오: 존재하지 않는 품목 ID로 검수 시도
       *
       * <p>관점: 존재하지 않는 리소스 검수 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하는 입고 접수, 존재하지 않는 품목 ID When: inspectInboundReceiptItem() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        Long receiptId = 1L;
        Long itemId = 999L;
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", receiptId);

        var command =
            inspectInboundReceiptItemCommand(itemId, BigDecimal.valueOf(100), BigDecimal.ZERO);

        given(inboundReceiptRepository.findById(receiptId)).willReturn(Optional.of(inboundReceipt));
        given(inboundReceiptItemRepository.findById(itemId)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    inboundReceiptItemService.inspectInboundReceiptItem(
                        receiptId, itemId, command, adminContext()))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
