package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.StockLevelFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.StockLevel;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.StockLevelRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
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

@DisplayName("StockLevelServiceImpl")
@ExtendWith(MockitoExtension.class)
class StockLevelServiceImplTest {

  @InjectMocks private StockLevelServiceImpl stockLevelService;

  @Mock private StockLevelRepository stockLevelRepository;
  @Mock private ProductRepository productRepository;
  @Mock private LocationRepository locationRepository;

  // ==================== getStockLevels ====================

  @Nested
  @DisplayName("getStockLevels 메서드는")
  class GetStockLevels {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getStockLevels() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = StockLevelSearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getStockLevels(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getStockLevel ====================

  @Nested
  @DisplayName("getStockLevel 메서드는")
  class GetStockLevel {

    @Nested
    @DisplayName("존재하는 재고 수준 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 재고 수준이 존재함 When: getStockLevel(1L) 호출 Then: 해당 재고 수준 정보 반환 */
      @Test
      @DisplayName("재고 수준 정보를 반환한다")
      void returnsStockLevelInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var stockLevel = stockLevel(product, location);
        ReflectionTestUtils.setField(stockLevel, "id", 1L);
        var context = adminContext();

        given(stockLevelRepository.findById(1L)).willReturn(Optional.of(stockLevel));

        // when
        var result = stockLevelService.getStockLevel(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.locationId()).isEqualTo(1L);
        assertThat(result.minQuantity()).isEqualByComparingTo(BigDecimal.valueOf(10));
        assertThat(result.maxQuantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(result.reorderPoint()).isEqualByComparingTo(BigDecimal.valueOf(20));
        assertThat(result.reorderQuantity()).isEqualByComparingTo(BigDecimal.valueOf(50));
        assertThat(result.replenishmentStrategy()).isEqualTo("FIFO");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고 수준 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 재고 수준이 존재하지 않음 When: getStockLevel(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(stockLevelRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.getStockLevel(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createStockLevel ====================

  @Nested
  @DisplayName("createStockLevel 메서드는")
  class CreateStockLevel {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * Given: 존재하는 제품, 로케이션과 중복되지 않는 조합의 생성 커맨드 When: createStockLevel() 호출 Then: 재고 수준이 생성되고 정보가
       * 반환됨
       */
      @Test
      @DisplayName("재고 수준을 생성하고 정보를 반환한다")
      void createsAndReturnsStockLevelInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var command = createStockLevelCommand(1L, 1L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(product));
        given(locationRepository.findById(1L)).willReturn(Optional.of(location));
        given(stockLevelRepository.existsByProductIdAndLocationId(1L, 1L)).willReturn(false);
        given(stockLevelRepository.save(any(StockLevel.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, StockLevel.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = stockLevelService.createStockLevel(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.locationId()).isEqualTo(1L);
        assertThat(result.minQuantity()).isEqualByComparingTo(BigDecimal.valueOf(10));

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(StockLevel.class);
        then(stockLevelRepository).should().save(captor.capture());
        var savedStockLevel = captor.getValue();
        assertThat(savedStockLevel.getMinQuantity()).isEqualByComparingTo(BigDecimal.valueOf(10));
        assertThat(savedStockLevel.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 제품 ID로 호출하면")
    class WithNonExistingProduct {

      /** Given: 존재하지 않는 제품 ID 999 When: createStockLevel() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createStockLevelCommand(999L, 1L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.createStockLevel(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 로케이션 ID로 호출하면")
    class WithNonExistingLocation {

      /** Given: 존재하지 않는 로케이션 ID 999 When: createStockLevel() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createStockLevelCommand(1L, 999L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(product));
        given(locationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.createStockLevel(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이미 존재하는 제품-로케이션 조합으로 호출하면")
    class WithDuplicateProductLocation {

      /** Given: 이미 존재하는 제품-로케이션 조합 When: createStockLevel() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var command = createStockLevelCommand(1L, 1L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(product));
        given(locationRepository.findById(1L)).willReturn(Optional.of(location));
        given(stockLevelRepository.existsByProductIdAndLocationId(1L, 1L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> stockLevelService.createStockLevel(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateStockLevel ====================

  @Nested
  @DisplayName("updateStockLevel 메서드는")
  class UpdateStockLevel {

    @Nested
    @DisplayName("존재하는 재고 수준을 수정하면")
    class WithExistingStockLevel {

      /** Given: ID가 1인 재고 수준이 존재함 When: updateStockLevel() 호출 Then: 재고 수준 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 재고 수준 정보를 반환한다")
      void updatesAndReturnsStockLevelInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var stockLevel = stockLevel(product, location);
        ReflectionTestUtils.setField(stockLevel, "id", 1L);
        var command = updateStockLevelCommand();
        var context = adminContext();

        given(stockLevelRepository.findById(1L)).willReturn(Optional.of(stockLevel));

        // when
        var result = stockLevelService.updateStockLevel(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.minQuantity()).isEqualByComparingTo(BigDecimal.valueOf(15));
        assertThat(result.maxQuantity()).isEqualByComparingTo(BigDecimal.valueOf(150));
        assertThat(result.reorderPoint()).isEqualByComparingTo(BigDecimal.valueOf(30));
        assertThat(result.reorderQuantity()).isEqualByComparingTo(BigDecimal.valueOf(60));
        assertThat(result.replenishmentStrategy()).isEqualTo("FEFO");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고 수준을 수정하면")
    class WithNonExistingStockLevel {

      /** Given: ID가 999인 재고 수준이 존재하지 않음 When: updateStockLevel() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateStockLevelCommand();
        var context = adminContext();

        given(stockLevelRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.updateStockLevel(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteStockLevel ====================

  @Nested
  @DisplayName("deleteStockLevel 메서드는")
  class DeleteStockLevel {

    @Nested
    @DisplayName("존재하는 재고 수준을 삭제하면")
    class WithExistingStockLevel {

      /** Given: ID가 1인 재고 수준이 존재함 When: deleteStockLevel() 호출 Then: 재고 수준이 비활성화됨 (soft delete) */
      @Test
      @DisplayName("재고 수준을 비활성화한다")
      void deactivatesStockLevel() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var stockLevel = stockLevel(product, location);
        ReflectionTestUtils.setField(stockLevel, "id", 1L);
        var context = adminContext();

        given(stockLevelRepository.findById(1L)).willReturn(Optional.of(stockLevel));

        // when
        stockLevelService.deleteStockLevel(1L, context);

        // then
        assertThat(stockLevel.getActive()).isFalse();
        assertThat(stockLevel.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고 수준을 삭제하면")
    class WithNonExistingStockLevel {

      /** Given: ID가 999인 재고 수준이 존재하지 않음 When: deleteStockLevel() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(stockLevelRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.deleteStockLevel(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getStockLevelHistory ====================

  @Nested
  @DisplayName("getStockLevelHistory 메서드는")
  class GetStockLevelHistory {

    /**
     * Given: 재고 수준 ID, 페이지 요청, 컨텍스트가 주어짐 When: getStockLevelHistory() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long id = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getStockLevelHistory(id, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getReorderNeededStockLevels ====================

  @Nested
  @DisplayName("getReorderNeededStockLevels 메서드는")
  class GetReorderNeededStockLevels {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getReorderNeededStockLevels() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> stockLevelService.getReorderNeededStockLevels(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
