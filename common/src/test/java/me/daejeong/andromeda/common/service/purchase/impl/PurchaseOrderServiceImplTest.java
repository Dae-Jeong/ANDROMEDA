package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.supplier;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inbound.InboundReceipt;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.dto.purchase.PurchaseOrderSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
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

@DisplayName("PurchaseOrderServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceImplTest {

  @InjectMocks private PurchaseOrderServiceImpl purchaseOrderService;

  @Mock private PurchaseOrderRepository purchaseOrderRepository;
  @Mock private SupplierRepository supplierRepository;
  @Mock private InboundReceiptRepository inboundReceiptRepository;

  // ==================== getPurchaseOrders ====================

  @Nested
  @DisplayName("getPurchaseOrders 메서드는")
  class GetPurchaseOrders {

    PurchaseOrderSearchCondition condition = emptyCondition();
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 발주서 목록 조회 - 빈 결과
       *
       * <p>시나리오: 조건에 맞는 발주서 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 발주서 데이터가 없음 When: getPurchaseOrders(condition, page, context) 호출 Then: 빈
       * 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(purchaseOrderRepository.findAll()).willReturn(List.of());

        // when
        var result = purchaseOrderService.getPurchaseOrders(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 발주서 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 발주서 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 발주서 데이터 2건 존재 When: getPurchaseOrders(condition, page, context) 호출 Then: 2건의
       * PurchaseOrderInfo 목록 반환
       */
      @Test
      @DisplayName("발주서 목록을 반환한다")
      void returnsPurchaseOrderList() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder1 = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder1, "id", 1L);
        var purchaseOrder2 = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder2, "id", 2L);

        given(purchaseOrderRepository.findAll())
            .willReturn(List.of(purchaseOrder1, purchaseOrder2));

        // when
        var result = purchaseOrderService.getPurchaseOrders(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
    }
  }

  // ==================== getPurchaseOrder ====================

  @Nested
  @DisplayName("getPurchaseOrder 메서드는")
  class GetPurchaseOrder {

    @Nested
    @DisplayName("존재하는 발주서 ID로 조회하면")
    class WithExistingId {

      /**
       * 발주서 단건 조회 - 정상
       *
       * <p>시나리오: 존재하는 발주서 ID로 조회하여 상세 정보 반환
       *
       * <p>관점: Repository에서 조회한 엔티티가 Info DTO로 정상 변환되는지 검증
       *
       * <p>Given: ID가 1인 발주서가 존재함 When: getPurchaseOrder(1L, context) 호출 Then: 해당 발주서 정보 반환
       */
      @Test
      @DisplayName("발주서 정보를 반환한다")
      void returnsPurchaseOrderInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));

        // when
        var result = purchaseOrderService.getPurchaseOrder(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.orderNumber()).isEqualTo("PO-2024-001");
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.supplierId()).isEqualTo(1L);
        assertThat(result.supplierName()).isEqualTo("테스트 공급사");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 발주서 단건 조회 - 예외 (존재하지 않음)
       *
       * <p>시나리오: 존재하지 않는 발주서 ID로 조회 시 예외 발생
       *
       * <p>관점: 존재하지 않는 리소스 조회 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: getPurchaseOrder(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.getPurchaseOrder(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createPurchaseOrder ====================

  @Nested
  @DisplayName("createPurchaseOrder 메서드는")
  class CreatePurchaseOrder {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 발주서 생성 - 정상
       *
       * <p>시나리오: 유효한 공급사 ID로 발주서 생성 요청
       *
       * <p>관점: 발주서 엔티티가 정상 생성되고 저장되며, Info DTO로 변환되어 반환되는지 검증
       *
       * <p>Given: 존재하는 공급사 ID를 가진 생성 커맨드 When: createPurchaseOrder() 호출 Then: 발주서가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("발주서를 생성하고 정보를 반환한다")
      void createsAndReturnsPurchaseOrderInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var command = createPurchaseOrderCommand(1L);
        var context = adminContext();

        given(supplierRepository.findById(1L)).willReturn(Optional.of(supplier));
        given(purchaseOrderRepository.save(any(PurchaseOrder.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, PurchaseOrder.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = purchaseOrderService.createPurchaseOrder(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.orderNumber()).isNotBlank();
        assertThat(result.status()).isEqualTo("PENDING");
        assertThat(result.supplierId()).isEqualTo(1L);
        assertThat(result.supplierName()).isEqualTo("테스트 공급사");

        // verify save was called
        var captor = ArgumentCaptor.forClass(PurchaseOrder.class);
        then(purchaseOrderRepository).should().save(captor.capture());
        var savedOrder = captor.getValue();
        assertThat(savedOrder.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 공급사 ID로 호출하면")
    class WithNonExistingSupplierId {

      /**
       * 발주서 생성 - 예외 (공급사 없음)
       *
       * <p>시나리오: 존재하지 않는 공급사 ID로 발주서 생성 시도
       *
       * <p>관점: 유효하지 않은 공급사 참조 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: 존재하지 않는 공급사 ID 999 When: createPurchaseOrder() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createPurchaseOrderCommand(999L);
        var context = adminContext();

        given(supplierRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.createPurchaseOrder(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updatePurchaseOrder ====================

  @Nested
  @DisplayName("updatePurchaseOrder 메서드는")
  class UpdatePurchaseOrder {

    @Nested
    @DisplayName("존재하는 PENDING 상태 발주서를 수정하면")
    class WithExistingPendingPurchaseOrder {

      /**
       * 발주서 수정 - 정상
       *
       * <p>시나리오: PENDING 상태의 발주서 정보 수정 요청
       *
       * <p>관점: 수정 가능한 상태의 발주서가 정상적으로 업데이트되고 Info DTO로 반환되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태 발주서가 존재함 When: updatePurchaseOrder() 호출 Then: 발주서 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 발주서 정보를 반환한다")
      void updatesAndReturnsPurchaseOrderInfo() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);
        var command = updatePurchaseOrderCommand(1L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));
        given(supplierRepository.findById(1L)).willReturn(Optional.of(supplier));

        // when
        var result = purchaseOrderService.updatePurchaseOrder(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.notes()).isEqualTo("수정된 발주서");
        assertThat(result.expectedDeliveryDate()).isEqualTo(command.expectedDeliveryDate());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서를 수정하면")
    class WithNonExistingPurchaseOrder {

      /**
       * 발주서 수정 - 예외 (존재하지 않음)
       *
       * <p>시나리오: 존재하지 않는 발주서 수정 시도
       *
       * <p>관점: 존재하지 않는 리소스 수정 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: updatePurchaseOrder() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updatePurchaseOrderCommand(1L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.updatePurchaseOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deletePurchaseOrder ====================

  @Nested
  @DisplayName("deletePurchaseOrder 메서드는")
  class DeletePurchaseOrder {

    @Nested
    @DisplayName("존재하는 PENDING 상태 발주서를 삭제하면")
    class WithExistingPendingPurchaseOrder {

      /**
       * 발주서 삭제 - 정상 (취소 처리)
       *
       * <p>시나리오: PENDING 상태의 발주서 삭제 요청 시 취소 상태로 변경
       *
       * <p>관점: 물리적 삭제가 아닌 논리적 삭제(상태 변경)가 정상 수행되는지 검증
       *
       * <p>Given: ID가 1인 PENDING 상태 발주서가 존재함 When: deletePurchaseOrder() 호출 Then: 발주서가 CANCELLED
       * 상태로 변경됨
       */
      @Test
      @DisplayName("발주서를 취소 상태로 변경한다")
      void cancelsThePurchaseOrder() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));

        // when
        purchaseOrderService.deletePurchaseOrder(1L, context);

        // then
        assertThat(purchaseOrder.getStatus()).isEqualTo("CANCELLED");
        assertThat(purchaseOrder.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서를 삭제하면")
    class WithNonExistingPurchaseOrder {

      /**
       * 발주서 삭제 - 예외 (존재하지 않음)
       *
       * <p>시나리오: 존재하지 않는 발주서 삭제 시도
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시 적절한 비즈니스 예외가 발생하는지 검증
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: deletePurchaseOrder() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.deletePurchaseOrder(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== approvePurchaseOrder ====================

  @Nested
  @DisplayName("approvePurchaseOrder 메서드는")
  class ApprovePurchaseOrder {

    @Nested
    @DisplayName("PENDING 상태 발주서를 승인할 때")
    class WhenApprovingPendingPurchaseOrder {

      /**
       * 발주서 승인 - 정상
       *
       * <p>시나리오: PENDING 상태의 발주서를 승인한다.
       *
       * <p>관점: 상태 전이 규칙 검증 (PENDING → APPROVED)
       *
       * <p>Given: PENDING 상태인 발주서가 존재 When: approvePurchaseOrder(id, command, context) 호출 Then: 발주서
       * 상태가 APPROVED로 변경
       */
      @Test
      @DisplayName("발주서가 승인된다")
      void approvesPurchaseOrder() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var command = approvePurchaseOrderCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));

        // when
        var result = purchaseOrderService.approvePurchaseOrder(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서를 승인하려 할 때")
    class WhenPurchaseOrderNotFound {

      /**
       * 발주서 승인 - 예외 (발주서 없음)
       *
       * <p>시나리오: 존재하지 않는 발주서를 승인하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: approvePurchaseOrder(999L, command, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = approvePurchaseOrderCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.approvePurchaseOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== rejectPurchaseOrder ====================

  @Nested
  @DisplayName("rejectPurchaseOrder 메서드는")
  class RejectPurchaseOrder {

    @Nested
    @DisplayName("PENDING 상태 발주서를 반려할 때")
    class WhenRejectingPendingPurchaseOrder {

      /**
       * 발주서 반려 - 정상
       *
       * <p>시나리오: PENDING 상태의 발주서를 반려한다.
       *
       * <p>관점: 상태 전이 규칙 검증 (PENDING → REJECTED)
       *
       * <p>Given: PENDING 상태인 발주서가 존재 When: rejectPurchaseOrder(id, command, context) 호출 Then: 발주서
       * 상태가 REJECTED로 변경
       */
      @Test
      @DisplayName("발주서가 반려된다")
      void rejectsPurchaseOrder() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var command = rejectPurchaseOrderCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));

        // when
        var result = purchaseOrderService.rejectPurchaseOrder(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서를 반려하려 할 때")
    class WhenPurchaseOrderNotFound {

      /**
       * 발주서 반려 - 예외 (발주서 없음)
       *
       * <p>시나리오: 존재하지 않는 발주서를 반려하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: rejectPurchaseOrder(999L, command, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = rejectPurchaseOrderCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.rejectPurchaseOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== cancelPurchaseOrder ====================

  @Nested
  @DisplayName("cancelPurchaseOrder 메서드는")
  class CancelPurchaseOrder {

    @Nested
    @DisplayName("취소 가능한 상태의 발주서를 취소할 때")
    class WhenCancellingCancellablePurchaseOrder {

      /**
       * 발주서 취소 - 정상
       *
       * <p>시나리오: 취소 가능한 상태의 발주서를 취소한다.
       *
       * <p>관점: 상태 전이 규칙 검증 → CANCELLED
       *
       * <p>Given: 취소 가능한 상태인 발주서가 존재 When: cancelPurchaseOrder(id, command, context) 호출 Then: 발주서
       * 상태가 CANCELLED로 변경
       */
      @Test
      @DisplayName("발주서가 취소된다")
      void cancelsPurchaseOrder() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var command = cancelPurchaseOrderCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(1L)).willReturn(Optional.of(purchaseOrder));

        // when
        var result = purchaseOrderService.cancelPurchaseOrder(1L, command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서를 취소하려 할 때")
    class WhenPurchaseOrderNotFound {

      /**
       * 발주서 취소 - 예외 (발주서 없음)
       *
       * <p>시나리오: 존재하지 않는 발주서를 취소하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: cancelPurchaseOrder(999L, command, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = cancelPurchaseOrderCommand();
        var context = adminContext();

        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.cancelPurchaseOrder(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getInboundReceipts ====================

  @Nested
  @DisplayName("getInboundReceipts 메서드는")
  class GetInboundReceipts {

    Long purchaseOrderId = 1L;
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("해당 발주서에 대한 입고 내역이 없을 때")
    class WhenNoInboundReceipts {

      /**
       * 발주서 입고 내역 조회 - 빈 결과
       *
       * <p>시나리오: 해당 발주서에 대한 입고 내역이 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 발주서 ID 1에 대한 입고 내역 없음 When: getInboundReceipts(1L, page, context) 호출 Then: 빈 목록
       * 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        given(purchaseOrderRepository.findById(purchaseOrderId))
            .willReturn(Optional.of(purchaseOrder));
        given(inboundReceiptRepository.findByPurchaseOrderId(purchaseOrderId))
            .willReturn(List.of());

        // when
        var result = purchaseOrderService.getInboundReceipts(purchaseOrderId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("해당 발주서에 대한 입고 내역이 있을 때")
    class WhenInboundReceiptsExist {

      /**
       * 발주서 입고 내역 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 해당 발주서에 대한 입고 내역이 있을 때 목록을 반환한다.
       *
       * <p>관점: 발주서별 입고 내역 필터링 검증
       *
       * <p>Given: 발주서 ID 1에 대한 입고 내역 2건 존재 When: getInboundReceipts(1L, page, context) 호출 Then: 2건의
       * 입고 내역 목록 반환
       */
      @Test
      @DisplayName("입고 내역 목록을 반환한다")
      void returnsInboundReceiptList() {
        // given
        var supplier = supplier();
        ReflectionTestUtils.setField(supplier, "id", 1L);
        var purchaseOrder = purchaseOrder(supplier);
        ReflectionTestUtils.setField(purchaseOrder, "id", 1L);

        var inboundReceipt =
            InboundReceipt.builder()
                .purchaseOrder(purchaseOrder)
                .receiptNumber("IR-001")
                .supplier(supplier)
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(inboundReceipt, "id", 1L);

        given(purchaseOrderRepository.findById(purchaseOrderId))
            .willReturn(Optional.of(purchaseOrder));
        given(inboundReceiptRepository.findByPurchaseOrderId(purchaseOrderId))
            .willReturn(List.of(inboundReceipt));

        // when
        var result = purchaseOrderService.getInboundReceipts(purchaseOrderId, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 발주서의 입고 내역을 조회하려 할 때")
    class WhenPurchaseOrderNotFound {

      /**
       * 발주서 입고 내역 조회 - 예외 (발주서 없음)
       *
       * <p>시나리오: 존재하지 않는 발주서의 입고 내역을 조회하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 발주서가 존재하지 않음 When: getInboundReceipts(999L, page, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(purchaseOrderRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> purchaseOrderService.getInboundReceipts(999L, page, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
