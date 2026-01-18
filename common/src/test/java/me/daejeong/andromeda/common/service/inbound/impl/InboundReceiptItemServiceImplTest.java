package me.daejeong.andromeda.common.service.inbound.impl;

import static me.daejeong.andromeda.common.fixture.InboundReceiptFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptItemRepository;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("InboundReceiptItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class InboundReceiptItemServiceImplTest {

  @InjectMocks private InboundReceiptItemServiceImpl inboundReceiptItemService;

  @Mock private InboundReceiptItemRepository inboundReceiptItemRepository;
  @Mock private InboundReceiptRepository inboundReceiptRepository;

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

  @Nested
  @DisplayName("addInboundReceiptItem 메서드는")
  class AddInboundReceiptItem {

    /**
     * Given: 입고 접수 ID, 품목 생성 커맨드, 컨텍스트가 주어짐 When: addInboundReceiptItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var receiptId = 1L;
      var command = createInboundReceiptItemCommand(1L);
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inboundReceiptItemService.addInboundReceiptItem(receiptId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateInboundReceiptItem 메서드는")
  class UpdateInboundReceiptItem {

    /**
     * Given: 입고 접수 ID, 품목 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateInboundReceiptItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var receiptId = 1L;
      var itemId = 1L;
      var command = updateInboundReceiptItemCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  inboundReceiptItemService.updateInboundReceiptItem(
                      receiptId, itemId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteInboundReceiptItem 메서드는")
  class DeleteInboundReceiptItem {

    /**
     * Given: 입고 접수 ID, 품목 ID, 컨텍스트가 주어짐 When: deleteInboundReceiptItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var receiptId = 1L;
      var itemId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inboundReceiptItemService.deleteInboundReceiptItem(receiptId, itemId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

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
