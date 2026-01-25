package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseSuggestionFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.dto.purchase.ApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.BulkApprovePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.GeneratePurchaseSuggestionCommand;
import me.daejeong.andromeda.common.dto.purchase.RejectPurchaseSuggestionCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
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

    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 발주 제안 목록 조회 - 빈 결과
       *
       * <p>시나리오: 조건에 맞는 발주 제안 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 발주 제안 데이터가 없음 When: getPurchaseSuggestions(page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(purchaseSuggestionRepository.findAll()).willReturn(List.of());

        // when
        var result = purchaseSuggestionService.getPurchaseSuggestions(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 발주 제안 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 발주 제안 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 발주 제안 데이터 2건 존재 When: getPurchaseSuggestions(page, context) 호출 Then: 2건의
       * PurchaseSuggestionInfo 목록 반환
       */
      @Test
      @DisplayName("발주 제안 목록을 반환한다")
      void returnsPurchaseSuggestionList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var suggestion1 = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion1, "id", 1L);
        var suggestion2 = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion2, "id", 2L);

        given(purchaseSuggestionRepository.findAll()).willReturn(List.of(suggestion1, suggestion2));

        // when
        var result = purchaseSuggestionService.getPurchaseSuggestions(page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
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
       * 발주 제안 단건 조회 - 정상
       *
       * <p>시나리오: 존재하는 발주 제안 ID로 조회하여 상세 정보 반환
       *
       * <p>관점: Repository에서 조회한 엔티티가 Info DTO로 정상 변환되는지 검증
       *
       * <p>Given: ID가 1인 발주 제안이 존재함 When: getPurchaseSuggestion(1L, context) 호출 Then: 해당 발주 제안 정보
       * 반환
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
       * 발주 제안 단건 조회 - 예외 (존재하지 않음)
       *
       * <p>시나리오: 존재하지 않는 발주 제안 ID로 조회 시 예외 발생
       *
       * <p>관점: 존재하지 않는 리소스 조회 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주 제안이 존재하지 않음 When: getPurchaseSuggestion(999L, context) 호출 Then:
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

    ServiceContext context = adminContext();

    @Nested
    @DisplayName("커맨드를 전달하면")
    class WithCommand {

      /**
       * 발주 제안 생성 - 빈 목록 반환 (TODO: 향후 구현 예정)
       *
       * <p>시나리오: 발주 제안 생성 커맨드를 전달하면 현재는 빈 목록을 반환한다.
       *
       * <p>관점: 현재 미구현 상태에서 빈 목록을 반환하는지 검증. 향후 재고 분석 기반 자동 발주 제안 생성 로직 구현 예정
       *
       * <p>Given: 생성 커맨드가 주어짐 When: generatePurchaseSuggestions(command, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다 (TODO: 향후 구현 예정)")
      void returnsEmptyList() {
        // given
        GeneratePurchaseSuggestionCommand command =
            GeneratePurchaseSuggestionCommand.builder().build();

        // when
        var result = purchaseSuggestionService.generatePurchaseSuggestions(command, context);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== approvePurchaseSuggestion ====================

  @Nested
  @DisplayName("approvePurchaseSuggestion 메서드는")
  class ApprovePurchaseSuggestion {

    @Nested
    @DisplayName("PENDING 상태의 발주 제안을 승인하면")
    class WithPendingSuggestion {

      /**
       * 발주 제안 승인 - 정상
       *
       * <p>시나리오: PENDING 상태의 발주 제안을 승인하면 발주서가 생성된다.
       *
       * <p>관점: 발주 제안 승인 시 상태가 APPROVED로 변경되고 발주서가 생성되어 연결되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태 발주 제안이 존재함 When: approvePurchaseSuggestion(1L, command,
       * context) 호출 Then: 발주서 정보 반환 및 상태 변경
       */
      @Test
      @DisplayName("발주서를 생성하고 정보를 반환한다")
      void createsAndReturnsPurchaseOrderInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var suggestion = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion, "id", 1L);
        ApprovePurchaseSuggestionCommand command =
            ApprovePurchaseSuggestionCommand.builder().approvalNotes("승인 처리합니다").build();
        ServiceContext context = adminContext();

        given(purchaseSuggestionRepository.findById(1L)).willReturn(Optional.of(suggestion));
        given(purchaseOrderRepository.save(any(PurchaseOrder.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, PurchaseOrder.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = purchaseSuggestionService.approvePurchaseSuggestion(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.orderNumber()).isNotBlank();
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.notes()).isEqualTo("승인 처리합니다");

        // verify
        assertThat(suggestion.getStatus()).isEqualTo("ORDERED");
        then(purchaseOrderRepository).should().save(any(PurchaseOrder.class));
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주 제안 ID로 승인하면")
    class WithNonExistingId {

      /**
       * 발주 제안 승인 - 예외 (존재하지 않음)
       *
       * <p>시나리오: 존재하지 않는 발주 제안 ID로 승인 시도
       *
       * <p>관점: 존재하지 않는 리소스 승인 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주 제안이 존재하지 않음 When: approvePurchaseSuggestion(999L, command, context)
       * 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        ApprovePurchaseSuggestionCommand command =
            ApprovePurchaseSuggestionCommand.builder().approvalNotes("승인").build();
        ServiceContext context = adminContext();

        given(purchaseSuggestionRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> purchaseSuggestionService.approvePurchaseSuggestion(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== rejectPurchaseSuggestion ====================

  @Nested
  @DisplayName("rejectPurchaseSuggestion 메서드는")
  class RejectPurchaseSuggestion {

    @Nested
    @DisplayName("PENDING 상태의 발주 제안을 반려하면")
    class WithPendingSuggestion {

      /**
       * 발주 제안 반려 - 정상
       *
       * <p>시나리오: PENDING 상태의 발주 제안을 반려한다.
       *
       * <p>관점: 발주 제안 반려 시 상태가 REJECTED로 변경되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태 발주 제안이 존재함 When: rejectPurchaseSuggestion(1L, command, context)
       * 호출 Then: 상태가 REJECTED로 변경된 발주 제안 정보 반환
       */
      @Test
      @DisplayName("발주 제안을 반려하고 정보를 반환한다")
      void rejectsAndReturnsSuggestionInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var suggestion = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion, "id", 1L);
        RejectPurchaseSuggestionCommand command =
            RejectPurchaseSuggestionCommand.builder().rejectionReason("재고 충분").build();
        ServiceContext context = adminContext();

        given(purchaseSuggestionRepository.findById(1L)).willReturn(Optional.of(suggestion));

        // when
        var result = purchaseSuggestionService.rejectPurchaseSuggestion(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.status()).isEqualTo("REJECTED");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주 제안 ID로 반려하면")
    class WithNonExistingId {

      /**
       * 발주 제안 반려 - 예외 (존재하지 않음)
       *
       * <p>시나리오: 존재하지 않는 발주 제안 ID로 반려 시도
       *
       * <p>관점: 존재하지 않는 리소스 반려 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주 제안이 존재하지 않음 When: rejectPurchaseSuggestion(999L, command, context) 호출
       * Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        RejectPurchaseSuggestionCommand command =
            RejectPurchaseSuggestionCommand.builder().rejectionReason("반려").build();
        ServiceContext context = adminContext();

        given(purchaseSuggestionRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> purchaseSuggestionService.rejectPurchaseSuggestion(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== bulkApprovePurchaseSuggestions ====================

  @Nested
  @DisplayName("bulkApprovePurchaseSuggestions 메서드는")
  class BulkApprovePurchaseSuggestions {

    @Nested
    @DisplayName("빈 ID 목록으로 호출하면")
    class WithEmptyIdList {

      /**
       * 발주 제안 일괄 승인 - 빈 결과
       *
       * <p>시나리오: 빈 ID 목록으로 일괄 승인 요청 시 빈 목록을 반환한다.
       *
       * <p>관점: 빈 입력 처리 검증
       *
       * <p>Given: 빈 ID 목록이 주어짐 When: bulkApprovePurchaseSuggestions(command, context) 호출 Then: 빈 목록
       * 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        BulkApprovePurchaseSuggestionCommand command =
            BulkApprovePurchaseSuggestionCommand.builder()
                .suggestionIds(List.of())
                .approvalNotes("일괄 승인")
                .build();
        ServiceContext context = adminContext();

        // when
        var result = purchaseSuggestionService.bulkApprovePurchaseSuggestions(command, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("여러 ID를 포함한 목록으로 호출하면")
    class WithMultipleIds {

      /**
       * 발주 제안 일괄 승인 - 정상
       *
       * <p>시나리오: 여러 PENDING 상태 발주 제안을 일괄 승인한다.
       *
       * <p>관점: 다건 발주 제안 일괄 승인 시 각각 발주서가 생성되는지 검증
       *
       * <p>Given: ID가 1, 2인 PENDING 상태 발주 제안이 존재함 When: bulkApprovePurchaseSuggestions(command,
       * context) 호출 Then: 2건의 발주서 정보 반환
       */
      @Test
      @DisplayName("발주서 목록을 생성하고 반환한다")
      void createsAndReturnsPurchaseOrderList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var suggestion1 = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion1, "id", 1L);
        var suggestion2 = purchaseSuggestion(product, supplier);
        ReflectionTestUtils.setField(suggestion2, "id", 2L);
        BulkApprovePurchaseSuggestionCommand command =
            BulkApprovePurchaseSuggestionCommand.builder()
                .suggestionIds(List.of(1L, 2L))
                .approvalNotes("일괄 승인")
                .build();
        ServiceContext context = adminContext();

        given(purchaseSuggestionRepository.findById(1L)).willReturn(Optional.of(suggestion1));
        given(purchaseSuggestionRepository.findById(2L)).willReturn(Optional.of(suggestion2));
        given(purchaseOrderRepository.save(any(PurchaseOrder.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, PurchaseOrder.class);
                  ReflectionTestUtils.setField(saved, "id", System.nanoTime());
                  return saved;
                });

        // when
        var result = purchaseSuggestionService.bulkApprovePurchaseSuggestions(command, context);

        // then
        assertThat(result).hasSize(2);
        then(purchaseOrderRepository).should(times(2)).save(any(PurchaseOrder.class));
      }
    }
  }
}
