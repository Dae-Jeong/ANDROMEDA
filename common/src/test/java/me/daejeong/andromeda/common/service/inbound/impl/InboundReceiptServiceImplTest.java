package me.daejeong.andromeda.common.service.inbound.impl;

import static me.daejeong.andromeda.common.fixture.InboundReceiptFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inbound.InboundReceipt;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.fixture.InboundReceiptFixture;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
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

    InboundReceiptSearchCondition condition = InboundReceiptFixture.emptyCondition();
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 입고 목록 조회 - 빈 결과
       *
       * <p>시나리오: 조건에 맞는 입고 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 입고 데이터가 없음 When: getInboundReceipts(condition, page, context) 호출 Then: 빈
       * 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inboundReceiptRepository.findAll()).willReturn(List.of());

        // when
        var result = inboundReceiptService.getInboundReceipts(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 입고 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 입고 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 입고 데이터 2건 존재 When: getInboundReceipts(condition, page, context) 호출 Then: 2건의
       * InboundReceiptInfo 목록 반환
       */
      @Test
      @DisplayName("입고 목록을 반환한다")
      void returnsInboundReceiptList() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt1 = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt1, "id", 1L);
        var inboundReceipt2 = inboundReceipt(supplier, "IR-2024-002");
        ReflectionTestUtils.setField(inboundReceipt2, "id", 2L);

        given(inboundReceiptRepository.findAll())
            .willReturn(List.of(inboundReceipt1, inboundReceipt2));

        // when
        var result = inboundReceiptService.getInboundReceipts(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
    }
  }

  // ==================== getInboundReceipt ====================

  @Nested
  @DisplayName("getInboundReceipt 메서드는")
  class GetInboundReceipt {

    @Nested
    @DisplayName("존재하는 입고 ID로 조회하면")
    class WithExistingId {

      /**
       * 입고 단건 조회 - 정상
       *
       * <p>시나리오: 존재하는 입고 ID로 단건 조회
       *
       * <p>관점: 입고 ID로 조회 시 올바른 입고 정보(ID, 접수번호, 상태, 공급사ID)가 반환되는지 검증
       *
       * <p>Given: ID가 1인 입고가 존재함 When: getInboundReceipt(1L, context) 호출 Then: 해당 입고 정보 반환
       */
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
       * 입고 단건 조회 - 예외 (미존재 ID)
       *
       * <p>시나리오: 존재하지 않는 입고 ID로 단건 조회 시도
       *
       * <p>관점: 존재하지 않는 리소스 접근 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: ID가 999인 입고가 존재하지 않음 When: getInboundReceipt(999L, context) 호출 Then:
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

      /**
       * 입고 생성 - 정상
       *
       * <p>시나리오: 유효한 생성 커맨드로 새 입고 생성
       *
       * <p>관점: 생성된 입고의 ID, 접수번호, 초기 상태(PENDING), 공급사 연관관계, 생성자 정보가 올바르게 설정되는지 검증
       *
       * <p>Given: 유효한 생성 커맨드와 존재하는 공급사 ID When: createInboundReceipt() 호출 Then: 입고가 생성되고 정보가 반환됨
       */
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

      /**
       * 입고 생성 - 예외 (미존재 공급사)
       *
       * <p>시나리오: 존재하지 않는 공급사 ID로 입고 생성 시도
       *
       * <p>관점: 필수 연관 엔티티(공급사)가 존재하지 않을 때 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: 존재하지 않는 공급사 ID When: createInboundReceipt() 호출 Then: BusinessException 발생
       */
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

      /**
       * 입고 수정 - 정상
       *
       * <p>시나리오: 존재하는 PENDING 상태의 입고 정보 수정
       *
       * <p>관점: 수정 가능한 필드(입고일, 비고)가 올바르게 업데이트되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태 입고가 존재함 When: updateInboundReceipt() 호출 Then: 입고 정보가 수정되고 반환됨
       */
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

      /**
       * 입고 수정 - 예외 (미존재 ID)
       *
       * <p>시나리오: 존재하지 않는 입고 ID로 수정 시도
       *
       * <p>관점: 존재하지 않는 리소스 수정 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: ID가 999인 입고가 존재하지 않음 When: updateInboundReceipt() 호출 Then: BusinessException 발생
       */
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

      /**
       * 입고 삭제 - 정상 (논리 삭제)
       *
       * <p>시나리오: 존재하는 입고를 삭제(취소) 처리
       *
       * <p>관점: 물리 삭제가 아닌 상태 변경(CANCELLED)으로 논리 삭제되며, 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 입고가 존재함 When: deleteInboundReceipt() 호출 Then: 입고가 취소 상태로 변경됨
       */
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

      /**
       * 입고 삭제 - 예외 (미존재 ID)
       *
       * <p>시나리오: 존재하지 않는 입고 ID로 삭제 시도
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: ID가 999인 입고가 존재하지 않음 When: deleteInboundReceipt() 호출 Then: BusinessException 발생
       */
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

    @Nested
    @DisplayName("존재하는 PENDING 상태 입고를 검수하면")
    class WithExistingPendingInboundReceipt {

      /**
       * 입고 검수 - 정상
       *
       * <p>시나리오: PENDING 상태의 입고를 검수 처리한다.
       *
       * <p>관점: 상태 전이 규칙 검증 (PENDING → INSPECTING → INSPECTED)
       *
       * <p>Given: PENDING 상태인 입고가 존재 When: inspectInboundReceipt(id, command, context) 호출 Then: 입고
       * 상태가 INSPECTED로 변경
       */
      @Test
      @DisplayName("입고 상태가 INSPECTED로 변경된다")
      void changesStatusToInspected() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);
        var command = inspectInboundReceiptCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));

        // when
        var result = inboundReceiptService.inspectInboundReceipt(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("INSPECTED");
        assertThat(result.inspectedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고를 검수하면")
    class WithNonExistingInboundReceipt {

      /**
       * 입고 검수 - 예외 (미존재 ID)
       *
       * <p>시나리오: 존재하지 않는 입고 ID로 검수 시도
       *
       * <p>관점: 존재하지 않는 리소스 검수 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: ID가 999인 입고가 존재하지 않음 When: inspectInboundReceipt() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = inspectInboundReceiptCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptService.inspectInboundReceipt(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== completeInboundReceipt ====================

  @Nested
  @DisplayName("completeInboundReceipt 메서드는")
  class CompleteInboundReceipt {

    @Nested
    @DisplayName("존재하는 INSPECTED 상태 입고를 완료하면")
    class WithExistingInspectedInboundReceipt {

      /**
       * 입고 완료 - 정상
       *
       * <p>시나리오: INSPECTED 상태의 입고를 완료 처리한다.
       *
       * <p>관점: 상태 전이 규칙 검증 (INSPECTED → COMPLETED)
       *
       * <p>Given: INSPECTED 상태인 입고가 존재 When: completeInboundReceipt(id, command, context) 호출 Then:
       * 입고 상태가 COMPLETED로 변경
       */
      @Test
      @DisplayName("입고 상태가 COMPLETED로 변경된다")
      void changesStatusToCompleted() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);
        // INSPECTED 상태로 설정 (PENDING → INSPECTING → INSPECTED)
        inboundReceipt.startInspection(1L);
        inboundReceipt.completeInspection(1L);
        var command = completeInboundReceiptCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(1L)).willReturn(Optional.of(inboundReceipt));

        // when
        var result = inboundReceiptService.completeInboundReceipt(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("COMPLETED");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 입고를 완료하면")
    class WithNonExistingInboundReceipt {

      /**
       * 입고 완료 - 예외 (미존재 ID)
       *
       * <p>시나리오: 존재하지 않는 입고 ID로 완료 시도
       *
       * <p>관점: 존재하지 않는 리소스 완료 시 적절한 비즈니스 예외 발생 검증
       *
       * <p>Given: ID가 999인 입고가 존재하지 않음 When: completeInboundReceipt() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = completeInboundReceiptCommand();
        var context = adminContext();

        given(inboundReceiptRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> inboundReceiptService.completeInboundReceipt(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getPendingInspection ====================

  @Nested
  @DisplayName("getPendingInspection 메서드는")
  class GetPendingInspection {

    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("검수 대기 입고가 없을 때")
    class WhenNoPendingInspection {

      /**
       * 검수 대기 목록 조회 - 빈 결과
       *
       * <p>시나리오: PENDING 상태의 입고 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: PENDING 상태의 입고 데이터가 없음 When: getPendingInspection(page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inboundReceiptRepository.findByStatus("PENDING")).willReturn(List.of());

        // when
        var result = inboundReceiptService.getPendingInspection(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("검수 대기 입고가 있을 때")
    class WhenPendingInspectionExists {

      /**
       * 검수 대기 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: PENDING 상태의 입고 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: PENDING 상태 필터링 검증
       *
       * <p>Given: PENDING 상태의 입고 데이터 2건 존재 When: getPendingInspection(page, context) 호출 Then: 2건의
       * InboundReceiptInfo 목록 반환
       */
      @Test
      @DisplayName("검수 대기 입고 목록을 반환한다")
      void returnsPendingInspectionList() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var inboundReceipt1 = inboundReceipt(supplier);
        ReflectionTestUtils.setField(inboundReceipt1, "id", 1L);
        var inboundReceipt2 = inboundReceipt(supplier, "IR-2024-002");
        ReflectionTestUtils.setField(inboundReceipt2, "id", 2L);

        given(inboundReceiptRepository.findByStatus("PENDING"))
            .willReturn(List.of(inboundReceipt1, inboundReceipt2));

        // when
        var result = inboundReceiptService.getPendingInspection(page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).status()).isEqualTo("PENDING");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).status()).isEqualTo("PENDING");
      }
    }
  }
}
