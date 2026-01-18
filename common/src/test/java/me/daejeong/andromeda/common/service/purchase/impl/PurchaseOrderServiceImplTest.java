package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.SupplierFixture.supplier;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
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

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getPurchaseOrders() 호출 Then:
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
      assertThatThrownBy(() -> purchaseOrderService.getPurchaseOrders(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getPurchaseOrder ====================

  @Nested
  @DisplayName("getPurchaseOrder 메서드는")
  class GetPurchaseOrder {

    @Nested
    @DisplayName("존재하는 발주서 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 발주서가 존재함 When: getPurchaseOrder(1L, context) 호출 Then: 해당 발주서 정보 반환 */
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
       * Given: ID가 999인 발주서가 존재하지 않음 When: getPurchaseOrder(999L, context) 호출 Then:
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

      /** Given: 존재하는 공급사 ID를 가진 생성 커맨드 When: createPurchaseOrder() 호출 Then: 발주서가 생성되고 정보가 반환됨 */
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

      /** Given: 존재하지 않는 공급사 ID 999 When: createPurchaseOrder() 호출 Then: BusinessException 발생 */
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

      /** Given: ID가 1인 PENDING 상태 발주서가 존재함 When: updatePurchaseOrder() 호출 Then: 발주서 정보가 수정되고 반환됨 */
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

      /** Given: ID가 999인 발주서가 존재하지 않음 When: updatePurchaseOrder() 호출 Then: BusinessException 발생 */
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
       * Given: ID가 1인 PENDING 상태 발주서가 존재함 When: deletePurchaseOrder() 호출 Then: 발주서가 삭제됨 (취소 상태로 변경)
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

      /** Given: ID가 999인 발주서가 존재하지 않음 When: deletePurchaseOrder() 호출 Then: BusinessException 발생 */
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

    /**
     * Given: 발주서 ID, 승인 커맨드, 컨텍스트가 주어짐 When: approvePurchaseOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var command = approvePurchaseOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderService.approvePurchaseOrder(purchaseOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== rejectPurchaseOrder ====================

  @Nested
  @DisplayName("rejectPurchaseOrder 메서드는")
  class RejectPurchaseOrder {

    /**
     * Given: 발주서 ID, 반려 커맨드, 컨텍스트가 주어짐 When: rejectPurchaseOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var command = rejectPurchaseOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderService.rejectPurchaseOrder(purchaseOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== cancelPurchaseOrder ====================

  @Nested
  @DisplayName("cancelPurchaseOrder 메서드는")
  class CancelPurchaseOrder {

    /**
     * Given: 발주서 ID, 취소 커맨드, 컨텍스트가 주어짐 When: cancelPurchaseOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var command = cancelPurchaseOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderService.cancelPurchaseOrder(purchaseOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getInboundReceipts ====================

  @Nested
  @DisplayName("getInboundReceipts 메서드는")
  class GetInboundReceipts {

    /**
     * Given: 발주서 ID, 페이지 요청, 컨텍스트가 주어짐 When: getInboundReceipts() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderService.getInboundReceipts(purchaseOrderId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
