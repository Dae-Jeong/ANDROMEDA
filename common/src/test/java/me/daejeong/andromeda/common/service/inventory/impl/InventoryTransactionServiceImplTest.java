package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("InventoryTransactionServiceImpl")
@ExtendWith(MockitoExtension.class)
class InventoryTransactionServiceImplTest {

  @InjectMocks private InventoryTransactionServiceImpl inventoryTransactionService;

  @Mock private InventoryTransactionRepository inventoryTransactionRepository;

  @Nested
  @DisplayName("getTransactions 메서드는")
  class GetTransactions {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getTransactions() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = InventoryTransactionSearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inventoryTransactionService.getTransactions(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getTransaction 메서드는")
  class GetTransaction {

    /**
     * Given: 거래 ID와 컨텍스트가 주어짐 When: getTransaction() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long transactionId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryTransactionService.getTransaction(transactionId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getTransactionsByReference 메서드는")
  class GetTransactionsByReference {

    /**
     * Given: 참조 유형, 참조 ID, 페이지 요청, 컨텍스트가 주어짐 When: getTransactionsByReference() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      String referenceType = "PURCHASE_ORDER";
      Long referenceId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  inventoryTransactionService.getTransactionsByReference(
                      referenceType, referenceId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getTransactionsByProduct 메서드는")
  class GetTransactionsByProduct {

    /**
     * Given: 상품 ID, 페이지 요청, 컨텍스트가 주어짐 When: getTransactionsByProduct() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long productId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inventoryTransactionService.getTransactionsByProduct(productId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getTransactionsByLot 메서드는")
  class GetTransactionsByLot {

    /**
     * Given: LOT ID, 페이지 요청, 컨텍스트가 주어짐 When: getTransactionsByLot() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () -> inventoryTransactionService.getTransactionsByLot(lotId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("getTransactionsByLocation 메서드는")
  class GetTransactionsByLocation {

    /**
     * Given: 로케이션 ID, 페이지 요청, 컨텍스트가 주어짐 When: getTransactionsByLocation() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long locationId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(
              () ->
                  inventoryTransactionService.getTransactionsByLocation(locationId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
