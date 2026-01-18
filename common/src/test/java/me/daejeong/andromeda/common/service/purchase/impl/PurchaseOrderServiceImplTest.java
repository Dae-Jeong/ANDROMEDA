package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.PurchaseOrderFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("PurchaseOrderServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseOrderServiceImplTest {

  @InjectMocks private PurchaseOrderServiceImpl purchaseOrderService;

  @Mock private PurchaseOrderRepository purchaseOrderRepository;
  @Mock private InboundReceiptRepository inboundReceiptRepository;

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

  @Nested
  @DisplayName("getPurchaseOrder 메서드는")
  class GetPurchaseOrder {

    /**
     * Given: 발주서 ID와 컨텍스트가 주어짐 When: getPurchaseOrder() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseOrderService.getPurchaseOrder(purchaseOrderId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createPurchaseOrder 메서드는")
  class CreatePurchaseOrder {

    /**
     * Given: 발주서 생성 커맨드와 컨텍스트가 주어짐 When: createPurchaseOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command = createPurchaseOrderCommand(1L);
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseOrderService.createPurchaseOrder(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updatePurchaseOrder 메서드는")
  class UpdatePurchaseOrder {

    /**
     * Given: 발주서 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updatePurchaseOrder() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var command = updatePurchaseOrderCommand();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderService.updatePurchaseOrder(purchaseOrderId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deletePurchaseOrder 메서드는")
  class DeletePurchaseOrder {

    /**
     * Given: 발주서 ID와 컨텍스트가 주어짐 When: deletePurchaseOrder() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var purchaseOrderId = 1L;
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseOrderService.deletePurchaseOrder(purchaseOrderId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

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
