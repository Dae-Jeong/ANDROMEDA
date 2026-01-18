package me.daejeong.andromeda.common.service.outbound.impl;

import static me.daejeong.andromeda.common.fixture.OutboundShipmentFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("OutboundShipmentServiceImpl")
@ExtendWith(MockitoExtension.class)
class OutboundShipmentServiceImplTest {

  @InjectMocks private OutboundShipmentServiceImpl outboundShipmentService;

  @Mock private OutboundShipmentRepository outboundShipmentRepository;

  @Nested
  @DisplayName("getOutboundShipments 메서드는")
  class GetOutboundShipments {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getOutboundShipments() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      OutboundShipmentSearchCondition condition = emptyCondition();
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.getOutboundShipments(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getOutboundShipment 메서드는")
  class GetOutboundShipment {

    /**
     * Given: 출고 ID와 컨텍스트가 주어짐 When: getOutboundShipment() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long outboundShipmentId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.getOutboundShipment(outboundShipmentId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createOutboundShipment 메서드는")
  class CreateOutboundShipment {

    /**
     * Given: 출고 생성 커맨드와 컨텍스트가 주어짐 When: createOutboundShipment() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command = createOutboundShipmentCommand(1L);
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> outboundShipmentService.createOutboundShipment(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("shipOutbound 메서드는")
  class ShipOutbound {

    /**
     * Given: 출고 ID, 발송 커맨드, 컨텍스트가 주어짐 When: shipOutbound() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long outboundShipmentId = 1L;
      var command = shipOutboundCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.shipOutbound(outboundShipmentId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("completeOutbound 메서드는")
  class CompleteOutbound {

    /**
     * Given: 출고 ID, 완료 커맨드, 컨텍스트가 주어짐 When: completeOutbound() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long outboundShipmentId = 1L;
      var command = completeOutboundCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> outboundShipmentService.completeOutbound(outboundShipmentId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
