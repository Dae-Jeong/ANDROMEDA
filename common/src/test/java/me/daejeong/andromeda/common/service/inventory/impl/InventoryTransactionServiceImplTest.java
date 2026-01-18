package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.LotFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.InventoryTransaction;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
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
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("InventoryTransactionServiceImpl")
@ExtendWith(MockitoExtension.class)
class InventoryTransactionServiceImplTest {

  @InjectMocks private InventoryTransactionServiceImpl inventoryTransactionService;

  @Mock private InventoryTransactionRepository inventoryTransactionRepository;

  // ==================== getTransactions ====================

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

  // ==================== getTransaction ====================

  @Nested
  @DisplayName("getTransaction 메서드는")
  class GetTransaction {

    @Nested
    @DisplayName("존재하는 거래 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 거래가 존재함 When: getTransaction(1L) 호출 Then: 해당 거래 정보 반환 */
      @Test
      @DisplayName("거래 정보를 반환한다")
      void returnsTransactionInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var transaction =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction, "id", 1L);
        var context = adminContext();

        given(inventoryTransactionRepository.findById(1L)).willReturn(Optional.of(transaction));

        // when
        var result = inventoryTransactionService.getTransaction(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.transactionType()).isEqualTo("INBOUND");
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(result.afterQuantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
      }
    }

    @Nested
    @DisplayName("존재하지 않는 거래 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 거래가 존재하지 않음 When: getTransaction(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(inventoryTransactionRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryTransactionService.getTransaction(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getTransactionsByReference ====================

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

  // ==================== getTransactionsByProduct ====================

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

  // ==================== getTransactionsByLot ====================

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

  // ==================== getTransactionsByLocation ====================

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
