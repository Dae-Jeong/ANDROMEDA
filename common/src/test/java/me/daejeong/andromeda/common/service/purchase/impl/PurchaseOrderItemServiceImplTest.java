package me.daejeong.andromeda.common.service.purchase.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.dto.purchase.CreatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.dto.purchase.UpdatePurchaseOrderItemCommand;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderItemRepository;
import me.daejeong.andromeda.common.repository.purchase.PurchaseOrderRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("PurchaseOrderItemServiceImpl")
@ExtendWith(MockitoExtension.class)
class PurchaseOrderItemServiceImplTest {

  @InjectMocks private PurchaseOrderItemServiceImpl purchaseOrderItemService;

  @Mock private PurchaseOrderItemRepository purchaseOrderItemRepository;
  @Mock private PurchaseOrderRepository purchaseOrderRepository;

  @Nested
  @DisplayName("getPurchaseOrderItems 메서드는")
  class GetPurchaseOrderItems {

    /**
     * Given: 발주서 ID와 컨텍스트가 주어짐 When: getPurchaseOrderItems() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long poId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> purchaseOrderItemService.getPurchaseOrderItems(poId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("addPurchaseOrderItem 메서드는")
  class AddPurchaseOrderItem {

    /**
     * Given: 발주서 ID, 품목 생성 커맨드, 컨텍스트가 주어짐 When: addPurchaseOrderItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long poId = 1L;
      CreatePurchaseOrderItemCommand command =
          new CreatePurchaseOrderItemCommand(
              1L, new BigDecimal("10"), "EA", new BigDecimal("1000"), "테스트 품목");
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderItemService.addPurchaseOrderItem(poId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updatePurchaseOrderItem 메서드는")
  class UpdatePurchaseOrderItem {

    /**
     * Given: 발주서 ID, 품목 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updatePurchaseOrderItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long poId = 1L;
      Long itemId = 1L;
      UpdatePurchaseOrderItemCommand command =
          new UpdatePurchaseOrderItemCommand(
              new BigDecimal("20"), "EA", new BigDecimal("1500"), "수정된 품목");
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  purchaseOrderItemService.updatePurchaseOrderItem(poId, itemId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deletePurchaseOrderItem 메서드는")
  class DeletePurchaseOrderItem {

    /**
     * Given: 발주서 ID, 품목 ID, 컨텍스트가 주어짐 When: deletePurchaseOrderItem() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long poId = 1L;
      Long itemId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> purchaseOrderItemService.deletePurchaseOrderItem(poId, itemId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
