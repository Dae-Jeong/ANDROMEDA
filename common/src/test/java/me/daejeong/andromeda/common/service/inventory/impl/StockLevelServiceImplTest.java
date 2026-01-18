package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;
import me.daejeong.andromeda.common.repository.inventory.StockLevelRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("StockLevelServiceImpl")
@ExtendWith(MockitoExtension.class)
class StockLevelServiceImplTest {

  @InjectMocks private StockLevelServiceImpl stockLevelService;

  @Mock private StockLevelRepository stockLevelRepository;

  @Nested
  @DisplayName("getStockLevels 메서드는")
  class GetStockLevels {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getStockLevels() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = StockLevelSearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getStockLevels(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getStockLevel 메서드는")
  class GetStockLevel {

    /**
     * Given: 재고 수준 ID와 컨텍스트가 주어짐 When: getStockLevel() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long stockLevelId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getStockLevel(stockLevelId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createStockLevel 메서드는")
  class CreateStockLevel {

    /**
     * Given: 생성 커맨드와 컨텍스트가 주어짐 When: createStockLevel() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command =
          CreateStockLevelCommand.builder()
              .productId(1L)
              .locationId(1L)
              .minQuantity(new BigDecimal("10"))
              .maxQuantity(new BigDecimal("100"))
              .reorderPoint(new BigDecimal("20"))
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.createStockLevel(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateStockLevel 메서드는")
  class UpdateStockLevel {

    /**
     * Given: 재고 수준 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateStockLevel() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long stockLevelId = 1L;
      var command =
          UpdateStockLevelCommand.builder()
              .minQuantity(new BigDecimal("15"))
              .maxQuantity(new BigDecimal("150"))
              .reorderPoint(new BigDecimal("30"))
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.updateStockLevel(stockLevelId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteStockLevel 메서드는")
  class DeleteStockLevel {

    /**
     * Given: 재고 수준 ID와 컨텍스트가 주어짐 When: deleteStockLevel() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long stockLevelId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.deleteStockLevel(stockLevelId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getStockLevelHistory 메서드는")
  class GetStockLevelHistory {

    /**
     * Given: 재고 수준 ID, 페이지 요청, 컨텍스트가 주어짐 When: getStockLevelHistory() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long stockLevelId = 1L;
      var page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getStockLevelHistory(stockLevelId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getReorderNeededStockLevels 메서드는")
  class GetReorderNeededStockLevels {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getReorderNeededStockLevels() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getReorderNeededStockLevels(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
