package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.InventoryFixture.*;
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
import me.daejeong.andromeda.common.dto.inventory.AdjustInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
import me.daejeong.andromeda.common.dto.inventory.MoveInventoryCommand;
import me.daejeong.andromeda.common.dto.inventory.ReleaseReserveCommand;
import me.daejeong.andromeda.common.dto.inventory.ReserveInventoryCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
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

@DisplayName("InventoryServiceImpl")
@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

  @InjectMocks private InventoryServiceImpl inventoryService;

  @Mock private InventoryRepository inventoryRepository;
  @Mock private InventoryTransactionRepository inventoryTransactionRepository;

  // ==================== getInventory ====================

  @Nested
  @DisplayName("getInventory 메서드는")
  class GetInventory {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getInventory() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = InventorySearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.getInventory(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getInventoryById ====================

  @Nested
  @DisplayName("getInventoryById 메서드는")
  class GetInventoryById {

    @Nested
    @DisplayName("존재하는 재고 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 재고가 존재함 When: getInventoryById(1L) 호출 Then: 해당 재고 정보 반환 */
      @Test
      @DisplayName("재고 정보를 반환한다")
      void returnsInventoryInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var inventory = inventoryWithQuantity(product, lot, location, BigDecimal.valueOf(100));
        ReflectionTestUtils.setField(inventory, "id", 1L);
        var context = adminContext();

        given(inventoryRepository.findById(1L)).willReturn(Optional.of(inventory));

        // when
        var result = inventoryService.getInventoryById(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.lotId()).isEqualTo(1L);
        assertThat(result.locationId()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 재고가 존재하지 않음 When: getInventoryById(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(inventoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryService.getInventoryById(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== adjustInventory ====================

  @Nested
  @DisplayName("adjustInventory 메서드는")
  class AdjustInventory {

    /**
     * Given: 조정 커맨드와 컨텍스트가 주어짐 When: adjustInventory() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command =
          AdjustInventoryCommand.builder()
              .inventoryId(1L)
              .adjustmentQuantity(new BigDecimal("10"))
              .reason("테스트 조정")
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.adjustInventory(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== moveInventory ====================

  @Nested
  @DisplayName("moveInventory 메서드는")
  class MoveInventory {

    /**
     * Given: 이동 커맨드와 컨텍스트가 주어짐 When: moveInventory() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command =
          MoveInventoryCommand.builder()
              .inventoryId(1L)
              .toLocationId(2L)
              .quantity(new BigDecimal("10"))
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.moveInventory(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== reserveInventory ====================

  @Nested
  @DisplayName("reserveInventory 메서드는")
  class ReserveInventory {

    /**
     * Given: 예약 커맨드와 컨텍스트가 주어짐 When: reserveInventory() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command =
          ReserveInventoryCommand.builder().inventoryId(1L).quantity(new BigDecimal("10")).build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.reserveInventory(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== releaseReserve ====================

  @Nested
  @DisplayName("releaseReserve 메서드는")
  class ReleaseReserve {

    /**
     * Given: 예약 해제 커맨드와 컨텍스트가 주어짐 When: releaseReserve() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command =
          ReleaseReserveCommand.builder().inventoryId(1L).quantity(new BigDecimal("10")).build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.releaseReserve(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getAvailableInventory ====================

  @Nested
  @DisplayName("getAvailableInventory 메서드는")
  class GetAvailableInventory {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getAvailableInventory() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = InventorySearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.getAvailableInventory(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getLowStockInventory ====================

  @Nested
  @DisplayName("getLowStockInventory 메서드는")
  class GetLowStockInventory {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getLowStockInventory() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> inventoryService.getLowStockInventory(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
