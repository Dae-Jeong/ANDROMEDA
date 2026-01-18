package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseSuggestionFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseSuggestionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("PurchaseSuggestionServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseSuggestionServiceImplTest {

  @InjectMocks private PurchaseSuggestionServiceImpl purchaseSuggestionService;

  @Mock private PurchaseSuggestionRepository purchaseSuggestionRepository;
  @Mock private PurchaseOrderRepository purchaseOrderRepository;

  // ==================== getPurchaseSuggestions ====================

  @Nested
  @DisplayName("getPurchaseSuggestions 메서드는")
  class GetPurchaseSuggestions {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getPurchaseSuggestions() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseSuggestionService.getPurchaseSuggestions(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getPurchaseSuggestion ====================

  @Nested
  @DisplayName("getPurchaseSuggestion 메서드는")
  class GetPurchaseSuggestion {

    @Nested
    @DisplayName("존재하는 발주 제안 ID로 조회하면")
    class WithExistingId {

      /**
       * Given: ID가 1인 발주 제안이 존재함 When: getPurchaseSuggestion(1L, context) 호출 Then: 해당 발주 제안 정보 반환
       */
      @Test
      @DisplayName("발주 제안 정보를 반환한다")
      void returnsPurchaseSuggestionInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var suggestion = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion, "id", 1L);
        var context = adminContext();

        given(purchaseSuggestionRepository.findById(1L)).willReturn(Optional.of(suggestion));

        // when
        var result = purchaseSuggestionService.getPurchaseSuggestion(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.supplierId()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("PENDING");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주 제안 ID로 조회하면")
    class WithNonExistingId {

      /**
       * Given: ID가 999인 발주 제안이 존재하지 않음 When: getPurchaseSuggestion(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(purchaseSuggestionRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseSuggestionService.getPurchaseSuggestion(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== generatePurchaseSuggestions ====================

  @Nested
  @DisplayName("generatePurchaseSuggestions 메서드는")
  class GeneratePurchaseSuggestions {

    /**
     * Given: 생성 커맨드와 컨텍스트가 주어짐 When: generatePurchaseSuggestions() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseSuggestionService.generatePurchaseSuggestions(null, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== approvePurchaseSuggestion ====================

  @Nested
  @DisplayName("approvePurchaseSuggestion 메서드는")
  class ApprovePurchaseSuggestion {

    /**
     * Given: 제안 ID, 승인 커맨드, 컨텍스트가 주어짐 When: approvePurchaseSuggestion() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var suggestionId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  purchaseSuggestionService.approvePurchaseSuggestion(suggestionId, null, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== rejectPurchaseSuggestion ====================

  @Nested
  @DisplayName("rejectPurchaseSuggestion 메서드는")
  class RejectPurchaseSuggestion {

    /**
     * Given: 제안 ID, 반려 커맨드, 컨텍스트가 주어짐 When: rejectPurchaseSuggestion() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var suggestionId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseSuggestionService.rejectPurchaseSuggestion(suggestionId, null, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== bulkApprovePurchaseSuggestions ====================

  @Nested
  @DisplayName("bulkApprovePurchaseSuggestions 메서드는")
  class BulkApprovePurchaseSuggestions {

    /**
     * Given: 일괄 승인 커맨드와 컨텍스트가 주어짐 When: bulkApprovePurchaseSuggestions() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseSuggestionService.bulkApprovePurchaseSuggestions(null, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
