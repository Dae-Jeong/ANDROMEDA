package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseSuggestionRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("PurchaseSuggestionServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseSuggestionServiceImplTest {

  @InjectMocks private PurchaseSuggestionServiceImpl purchaseSuggestionService;

  @Mock private PurchaseSuggestionRepository purchaseSuggestionRepository;
  @Mock private PurchaseOrderRepository purchaseOrderRepository;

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
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseSuggestionService.getPurchaseSuggestions(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getPurchaseSuggestion 메서드는")
  class GetPurchaseSuggestion {

    /**
     * Given: 발주 제안 ID와 컨텍스트가 주어짐 When: getPurchaseSuggestion() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long suggestionId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseSuggestionService.getPurchaseSuggestion(suggestionId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
