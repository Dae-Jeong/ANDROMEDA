package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentItemRepository;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("OutboundShipmentItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class OutboundShipmentItemServiceImplTest {

  @InjectMocks private OutboundShipmentItemServiceImpl outboundShipmentItemService;

  @Mock private OutboundShipmentItemRepository outboundShipmentItemRepository;
  @Mock private OutboundShipmentRepository outboundShipmentRepository;

  @Nested
  @DisplayName("getOutboundShipmentItems 메서드는")
  class GetOutboundShipmentItems {

    /**
     * Given: 출고 ID와 컨텍스트가 주어짐 When: getOutboundShipmentItems() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long shipmentId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentItemService.getOutboundShipmentItems(shipmentId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("addOutboundShipmentItem 메서드는")
  class AddOutboundShipmentItem {

    /**
     * Given: 출고 ID, 품목 추가 커맨드, 컨텍스트가 주어짐 When: addOutboundShipmentItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long shipmentId = 1L;
      var command =
          new CreateOutboundShipmentItemCommand(1L, 1L, new BigDecimal("10"), "EA", "테스트 품목");
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  outboundShipmentItemService.addOutboundShipmentItem(shipmentId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateOutboundShipmentItem 메서드는")
  class UpdateOutboundShipmentItem {

    /**
     * Given: 출고 ID, 품목 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateOutboundShipmentItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long shipmentId = 1L;
      Long itemId = 1L;
      var command = new UpdateOutboundShipmentItemCommand(new BigDecimal("20"), "수정된 비고");
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  outboundShipmentItemService.updateOutboundShipmentItem(
                      shipmentId, itemId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteOutboundShipmentItem 메서드는")
  class DeleteOutboundShipmentItem {

    /**
     * Given: 출고 ID, 품목 ID, 컨텍스트가 주어짐 When: deleteOutboundShipmentItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long shipmentId = 1L;
      Long itemId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  outboundShipmentItemService.deleteOutboundShipmentItem(
                      shipmentId, itemId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
