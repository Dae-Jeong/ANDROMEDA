package me.daejeong.andromeda.common.service.inbound.impl;

import static me.daejeong.andromeda.common.fixture.InboundReceiptFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("InboundReceiptServiceImpl")
@ExtendWith(MockitoExtension.class)
class InboundReceiptServiceImplTest {

  @InjectMocks private InboundReceiptServiceImpl inboundReceiptService;

  @Mock private InboundReceiptRepository inboundReceiptRepository;

  @Nested
  @DisplayName("getInboundReceipts 메서드는")
  class GetInboundReceipts {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getInboundReceipts() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = emptyCondition();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inboundReceiptService.getInboundReceipts(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getInboundReceipt 메서드는")
  class GetInboundReceipt {

    /**
     * Given: 입고 ID와 컨텍스트가 주어짐 When: getInboundReceipt() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var inboundReceiptId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inboundReceiptService.getInboundReceipt(inboundReceiptId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createInboundReceipt 메서드는")
  class CreateInboundReceipt {

    /**
     * Given: 유효한 입고 접수 생성 커맨드와 관리자 컨텍스트 When: createInboundReceipt() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command = createInboundReceiptCommand(1L);
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inboundReceiptService.createInboundReceipt(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateInboundReceipt 메서드는")
  class UpdateInboundReceipt {

    /**
     * Given: 입고 ID, 수정 커맨드, 관리자 컨텍스트가 주어짐 When: updateInboundReceipt() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var inboundReceiptId = 1L;
      var command = updateInboundReceiptCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inboundReceiptService.updateInboundReceipt(inboundReceiptId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteInboundReceipt 메서드는")
  class DeleteInboundReceipt {

    /**
     * Given: 입고 ID와 컨텍스트가 주어짐 When: deleteInboundReceipt() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var inboundReceiptId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inboundReceiptService.deleteInboundReceipt(inboundReceiptId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("inspectInboundReceipt 메서드는")
  class InspectInboundReceipt {

    /**
     * Given: 입고 ID, 검수 커맨드, 관리자 컨텍스트가 주어짐 When: inspectInboundReceipt() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var inboundReceiptId = 1L;
      var command = inspectInboundReceiptCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inboundReceiptService.inspectInboundReceipt(inboundReceiptId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("completeInboundReceipt 메서드는")
  class CompleteInboundReceipt {

    /**
     * Given: 입고 ID, 완료 커맨드, 관리자 컨텍스트가 주어짐 When: completeInboundReceipt() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var inboundReceiptId = 1L;
      var command = completeInboundReceiptCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  inboundReceiptService.completeInboundReceipt(inboundReceiptId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getPendingInspection 메서드는")
  class GetPendingInspection {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getPendingInspection() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inboundReceiptService.getPendingInspection(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
