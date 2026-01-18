package me.daejeong.andromeda.common.service.inbound.impl;

import static me.daejeong.andromeda.common.fixture.InboundReceiptFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inbound.InboundReceiptItem;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptItemRepository;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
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

  // ==================== getInboundReceiptItems ====================

  @Nested
  @DisplayName("getInboundReceiptItems 메서드는")
  class GetInboundReceiptItems {

    /**
     * Given: 입고 접수 ID와 컨텍스트가 주어짐 When: getInboundReceiptItems() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var receiptId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inboundReceiptItemService.getInboundReceiptItems(receiptId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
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
       * Given: 존재하는 PENDING 상태의 입고 접수와 제품 When: addInboundReceiptItem() 호출 Then: 입고 품목이 생성되고 정보가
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

      /** Given: 존재하지 않는 입고 접수 ID When: addInboundReceiptItem() 호출 Then: BusinessException 발생 */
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
       * Given: 존재하는 입고 접수, 존재하지 않는 제품 ID When: addInboundReceiptItem() 호출 Then: BusinessException
       * 발생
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

      /** Given: ID가 1인 입고 품목이 존재함 When: updateInboundReceiptItem() 호출 Then: 입고 품목 정보가 수정되고 반환됨 */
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

      /** Given: 존재하지 않는 입고 접수 ID When: updateInboundReceiptItem() 호출 Then: BusinessException 발생 */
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
       * Given: 존재하는 입고 접수, 존재하지 않는 품목 ID When: updateInboundReceiptItem() 호출 Then:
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

      /** Given: ID가 1인 입고 품목이 존재함 When: deleteInboundReceiptItem() 호출 Then: 입고 품목이 삭제됨 */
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

      /** Given: 존재하지 않는 입고 접수 ID When: deleteInboundReceiptItem() 호출 Then: BusinessException 발생 */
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
       * Given: 존재하는 입고 접수, 존재하지 않는 품목 ID When: deleteInboundReceiptItem() 호출 Then:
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

    /**
     * Given: 입고 접수 ID, 품목 ID, 검수 커맨드, 컨텍스트가 주어짐 When: inspectInboundReceiptItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var receiptId = 1L;
      var itemId = 1L;
      var command =
          inspectInboundReceiptItemCommand(itemId, BigDecimal.valueOf(100), BigDecimal.ZERO);
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  inboundReceiptItemService.inspectInboundReceiptItem(
                      receiptId, itemId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
