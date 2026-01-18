package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LotFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.repository.inventory.LotRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("LotServiceImpl")
@ExtendWith(MockitoExtension.class)
class LotServiceImplTest {

  @InjectMocks private LotServiceImpl lotService;

  @Mock private LotRepository lotRepository;
  @Mock private InventoryTransactionRepository inventoryTransactionRepository;

  @Nested
  @DisplayName("getLots 메서드는")
  class GetLots {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getLots() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = emptyCondition();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLots(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getLot 메서드는")
  class GetLot {

    /** Given: LOT ID와 컨텍스트가 주어짐 When: getLot() 호출 Then: UnsupportedOperationException 발생 (미구현) */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLot(lotId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createLot 메서드는")
  class CreateLot {

    /**
     * Given: LOT 생성 커맨드와 컨텍스트가 주어짐 When: createLot() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command = createLotCommand(1L);
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.createLot(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateLot 메서드는")
  class UpdateLot {

    /**
     * Given: LOT ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateLot() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      var command = updateLotCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.updateLot(lotId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteLot 메서드는")
  class DeleteLot {

    /**
     * Given: LOT ID와 컨텍스트가 주어짐 When: deleteLot() 호출 Then: UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.deleteLot(lotId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getLotInventory 메서드는")
  class GetLotInventory {

    /**
     * Given: LOT ID와 컨텍스트가 주어짐 When: getLotInventory() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLotInventory(lotId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getLotTransactions 메서드는")
  class GetLotTransactions {

    /**
     * Given: LOT ID, 페이지 요청, 컨텍스트가 주어짐 When: getLotTransactions() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLotTransactions(lotId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getExpiringSoonLots 메서드는")
  class GetExpiringSoonLots {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getExpiringSoonLots() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getExpiringSoonLots(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
