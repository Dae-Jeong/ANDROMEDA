package me.daejeong.andromeda.common.service.inbound.impl;

import static me.daejeong.andromeda.common.fixture.InboundReceiptFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.inbound.InboundReceipt;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.InboundReceiptFixture;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("InboundReceiptServiceImpl")
@ExtendWith(MockitoExtension.class)
class InboundReceiptServiceImplTest {

  @InjectMocks private InboundReceiptServiceImpl inboundReceiptService;

  @Mock private InboundReceiptRepository inboundReceiptRepository;
  @Mock private SupplierRepository supplierRepository;

  // ==================== getInboundReceipts ====================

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
      var condition = InboundReceiptFixture.emptyCondition();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inboundReceiptService.getInboundReceipts(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getInboundReceipt ====================

  @Nested
  @DisplayName("getInboundReceipt 메서드는")
  class GetInboundReceipt {

    @Nested
    @DisplayName("존재하는 입고 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 입고가 존재함 When: getInboundReceipt(1L, context) 호출 Then: 해당 입고 정보 반환 */
      @Test
      @DisplayName("입고 정보를 반환한다")
      void returnsInboundReceiptInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));

        // when
        var result = inboundReceiptService.getInboundReceipt(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.receiptNumber()).isEqualTo("IR-2024-001");
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.supplierId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고 ID로 조회하면")
    class WithNonExistingId {

      /**
       * Given: ID가 999인 입고가 존재하지 않음 When: getInboundReceipt(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inboundReceiptService.getInboundReceipt(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createInboundReceipt ====================

  @Nested
  @DisplayName("createInboundReceipt 메서드는")
  class CreateInboundReceipt {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 유효한 생성 커맨드와 존재하는 공급사 ID When: createInboundReceipt() 호출 Then: 입고가 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("입고를 생성하고 정보를 반환한다")
      void createsAndReturnsInboundReceiptInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var command = createInboundReceiptCommand(1L);
        var context = adminContext();

        given(supplierRepository.findById(1L)).willReturn(Optional.of(supplier));
        given(inboundReceiptRepository.save(any(InboundReceipt.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, InboundReceipt.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = inboundReceiptService.createInboundReceipt(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.receiptNumber()).isNotNull();
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.supplierId()).isEqualTo(1L);
        assertThat(result.receivedDate()).isEqualTo(command.receivedDate());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(InboundReceipt.class);
        then(inboundReceiptRepository).should().save(captor.capture());
        var savedReceipt = captor.getValue();
        assertThat(savedReceipt.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 공급사 ID로 호출하면")
    class WithNonExistingSupplier {

      /** Given: 존재하지 않는 공급사 ID When: createInboundReceipt() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createInboundReceiptCommand(999L);
        var context = adminContext();

        given(supplierRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inboundReceiptService.createInboundReceipt(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateInboundReceipt ====================

  @Nested
  @DisplayName("updateInboundReceipt 메서드는")
  class UpdateInboundReceipt {

    @Nested
    @DisplayName("존재하는 입고를 수정하면")
    class WithExistingInboundReceipt {

      /** Given: ID가 1인 PENDING 상태 입고가 존재함 When: updateInboundReceipt() 호출 Then: 입고 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 입고 정보를 반환한다")
      void updatesAndReturnsInboundReceiptInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);
        var command = updateInboundReceiptCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));

        // when
        var result = inboundReceiptService.updateInboundReceipt(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.receivedDate()).isEqualTo(command.receivedDate());
        assertThat(result.notes()).isEqualTo(command.notes());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고를 수정하면")
    class WithNonExistingInboundReceipt {

      /** Given: ID가 999인 입고가 존재하지 않음 When: updateInboundReceipt() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateInboundReceiptCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inboundReceiptService.updateInboundReceipt(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteInboundReceipt ====================

  @Nested
  @DisplayName("deleteInboundReceipt 메서드는")
  class DeleteInboundReceipt {

    @Nested
    @DisplayName("존재하는 입고를 삭제하면")
    class WithExistingInboundReceipt {

      /** Given: ID가 1인 입고가 존재함 When: deleteInboundReceipt() 호출 Then: 입고가 취소 상태로 변경됨 */
      @Test
      @DisplayName("입고를 취소 상태로 변경한다")
      void cancelsInboundReceipt() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));

        // when
        inboundReceiptService.deleteInboundReceipt(1L, context);

        // then
        assertThat(inboundReceipt.getStatus()).isEqualTo("CANCELLED");
        assertThat(inboundReceipt.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고를 삭제하면")
    class WithNonExistingInboundReceipt {

      /** Given: ID가 999인 입고가 존재하지 않음 When: deleteInboundReceipt() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inboundReceiptService.deleteInboundReceipt(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== inspectInboundReceipt ====================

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

  // ==================== completeInboundReceipt ====================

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

  // ==================== getPendingInspection ====================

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
