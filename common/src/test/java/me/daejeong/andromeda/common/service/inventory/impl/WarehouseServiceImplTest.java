package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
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

@DisplayName("WarehouseServiceImpl")
@ExtendWith(MockitoExtension.class)
class WarehouseServiceImplTest {

  @InjectMocks private WarehouseServiceImpl warehouseService;

  @Mock private WarehouseRepository warehouseRepository;
  @Mock private LocationRepository locationRepository;
  @Mock private InventoryRepository inventoryRepository;

  // ==================== getWarehouses ====================

  @Nested
  @DisplayName("getWarehouses 메서드는")
  class GetWarehouses {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getWarehouses() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = emptyCondition();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> warehouseService.getWarehouses(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getWarehouse ====================

  @Nested
  @DisplayName("getWarehouse 메서드는")
  class GetWarehouse {

    @Nested
    @DisplayName("존재하는 창고 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 창고가 존재함 When: getWarehouse(1L) 호출 Then: 해당 창고 정보 반환 */
      @Test
      @DisplayName("창고 정보를 반환한다")
      void returnsWarehouseInfo() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var context = adminContext();
        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));

        // when
        var result = warehouseService.getWarehouse(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("WH-001");
        assertThat(result.name()).isEqualTo("메인 창고");
        assertThat(result.address()).isEqualTo("서울시 강남구 테헤란로 123");
        assertThat(result.active()).isTrue();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 창고 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 창고가 존재하지 않음 When: getWarehouse(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(warehouseRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> warehouseService.getWarehouse(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createWarehouse ====================

  @Nested
  @DisplayName("createWarehouse 메서드는")
  class CreateWarehouse {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /** Given: 중복되지 않는 창고 코드를 가진 생성 커맨드 When: createWarehouse() 호출 Then: 창고가 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("창고를 생성하고 정보를 반환한다")
      void createsAndReturnsWarehouseInfo() {
        // given
        var command = createWarehouseCommand();
        var context = adminContext();

        given(warehouseRepository.existsByCode(command.code())).willReturn(false);
        given(warehouseRepository.save(any(Warehouse.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Warehouse.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = warehouseService.createWarehouse(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.address()).isEqualTo(command.address());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Warehouse.class);
        then(warehouseRepository).should().save(captor.capture());
        var savedWarehouse = captor.getValue();
        assertThat(savedWarehouse.getCode()).isEqualTo(command.code());
        assertThat(savedWarehouse.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /** Given: 이미 존재하는 창고 코드 "WH-NEW" When: createWarehouse() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createWarehouseCommand();
        var context = adminContext();

        given(warehouseRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> warehouseService.createWarehouse(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateWarehouse ====================

  @Nested
  @DisplayName("updateWarehouse 메서드는")
  class UpdateWarehouse {

    @Nested
    @DisplayName("존재하는 창고를 수정하면")
    class WithExistingWarehouse {

      /** Given: ID가 1인 창고가 존재함 When: updateWarehouse() 호출 Then: 창고 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 창고 정보를 반환한다")
      void updatesAndReturnsWarehouseInfo() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var command = updateWarehouseCommand();
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));

        // when
        var result = warehouseService.updateWarehouse(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.address()).isEqualTo(command.address());
        assertThat(result.description()).isEqualTo(command.description());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 창고를 수정하면")
    class WithNonExistingWarehouse {

      /** Given: ID가 999인 창고가 존재하지 않음 When: updateWarehouse() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateWarehouseCommand();
        var context = adminContext();

        given(warehouseRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> warehouseService.updateWarehouse(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteWarehouse ====================

  @Nested
  @DisplayName("deleteWarehouse 메서드는")
  class DeleteWarehouse {

    @Nested
    @DisplayName("존재하는 창고를 삭제하면")
    class WithExistingWarehouse {

      /**
       * Given: ID가 1인 창고가 존재하고 활성 로케이션과 재고가 없음 When: deleteWarehouse() 호출 Then: 창고가 비활성화됨 (soft
       * delete)
       */
      @Test
      @DisplayName("창고를 비활성화한다")
      void deactivatesWarehouse() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
        given(locationRepository.existsByWarehouseIdAndActiveTrue(1L)).willReturn(false);
        given(inventoryRepository.existsByWarehouseIdAndQuantityGreaterThanZero(1L))
            .willReturn(false);

        // when
        warehouseService.deleteWarehouse(1L, context);

        // then
        assertThat(warehouse.getActive()).isFalse();
        assertThat(warehouse.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 창고를 삭제하면")
    class WithNonExistingWarehouse {

      /** Given: ID가 999인 창고가 존재하지 않음 When: deleteWarehouse() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(warehouseRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> warehouseService.deleteWarehouse(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("활성 로케이션이 있는 창고를 삭제하면")
    class WithActiveLocations {

      /** Given: ID가 1인 창고에 활성 로케이션이 존재함 When: deleteWarehouse() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
        given(locationRepository.existsByWarehouseIdAndActiveTrue(1L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> warehouseService.deleteWarehouse(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("재고가 있는 창고를 삭제하면")
    class WithExistingInventory {

      /** Given: ID가 1인 창고에 재고가 존재함 When: deleteWarehouse() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
        given(locationRepository.existsByWarehouseIdAndActiveTrue(1L)).willReturn(false);
        given(inventoryRepository.existsByWarehouseIdAndQuantityGreaterThanZero(1L))
            .willReturn(true);

        // when & then
        assertThatThrownBy(() -> warehouseService.deleteWarehouse(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getWarehouseLocations ====================

  @Nested
  @DisplayName("getWarehouseLocations 메서드는")
  class GetWarehouseLocations {

    /**
     * Given: 창고 ID, 페이지 요청, 컨텍스트가 주어짐 When: getWarehouseLocations() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long warehouseId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> warehouseService.getWarehouseLocations(warehouseId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
