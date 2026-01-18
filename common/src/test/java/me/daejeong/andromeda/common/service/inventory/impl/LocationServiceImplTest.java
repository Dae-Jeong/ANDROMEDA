package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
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

@DisplayName("LocationServiceImpl")
@ExtendWith(MockitoExtension.class)
class LocationServiceImplTest {

  @InjectMocks private LocationServiceImpl locationService;

  @Mock private LocationRepository locationRepository;
  @Mock private WarehouseRepository warehouseRepository;
  @Mock private InventoryRepository inventoryRepository;

  // ==================== getLocations ====================

  @Nested
  @DisplayName("getLocations 메서드는")
  class GetLocations {

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getLocations() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = LocationSearchCondition.builder().build();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> locationService.getLocations(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getLocation ====================

  @Nested
  @DisplayName("getLocation 메서드는")
  class GetLocation {

    @Nested
    @DisplayName("존재하는 로케이션 ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 로케이션이 존재함 When: getLocation(1L) 호출 Then: 해당 로케이션 정보 반환 */
      @Test
      @DisplayName("로케이션 정보를 반환한다")
      void returnsLocationInfo() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var context = adminContext();
        given(locationRepository.findById(1L)).willReturn(Optional.of(location));

        // when
        var result = locationService.getLocation(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("A-01-01-01");
        assertThat(result.locationType()).isEqualTo("STORAGE");
        assertThat(result.warehouseId()).isEqualTo(1L);
        assertThat(result.active()).isTrue();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 로케이션 ID로 조회하면")
    class WithNonExistingId {

      /** Given: ID가 999인 로케이션이 존재하지 않음 When: getLocation(999L) 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(locationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> locationService.getLocation(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createLocation ====================

  @Nested
  @DisplayName("createLocation 메서드는")
  class CreateLocation {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * Given: 존재하는 창고와 중복되지 않는 로케이션 코드를 가진 생성 커맨드 When: createLocation() 호출 Then: 로케이션이 생성되고 정보가
       * 반환됨
       */
      @Test
      @DisplayName("로케이션을 생성하고 정보를 반환한다")
      void createsAndReturnsLocationInfo() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var command = createLocationCommand(1L);
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
        given(locationRepository.existsByWarehouseIdAndCode(1L, command.code())).willReturn(false);
        given(locationRepository.save(any(Location.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Location.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = locationService.createLocation(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.locationType()).isEqualTo(command.locationType());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Location.class);
        then(locationRepository).should().save(captor.capture());
        var savedLocation = captor.getValue();
        assertThat(savedLocation.getCode()).isEqualTo(command.code());
        assertThat(savedLocation.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 창고 ID로 호출하면")
    class WithNonExistingWarehouse {

      /** Given: 존재하지 않는 창고 ID 999 When: createLocation() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createLocationCommand(999L);
        var context = adminContext();

        given(warehouseRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> locationService.createLocation(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /** Given: 창고 내에서 이미 존재하는 로케이션 코드 When: createLocation() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var command = createLocationCommand(1L);
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
        given(locationRepository.existsByWarehouseIdAndCode(1L, command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> locationService.createLocation(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateLocation ====================

  @Nested
  @DisplayName("updateLocation 메서드는")
  class UpdateLocation {

    @Nested
    @DisplayName("존재하는 로케이션을 수정하면")
    class WithExistingLocation {

      /** Given: ID가 1인 로케이션이 존재함 When: updateLocation() 호출 Then: 로케이션 정보가 수정되고 반환됨 */
      @Test
      @DisplayName("수정된 로케이션 정보를 반환한다")
      void updatesAndReturnsLocationInfo() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var command = updateLocationCommand();
        var context = adminContext();

        given(locationRepository.findById(1L)).willReturn(Optional.of(location));

        // when
        var result = locationService.updateLocation(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.zone()).isEqualTo(command.zone());
        assertThat(result.locationType()).isEqualTo(command.locationType());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 로케이션을 수정하면")
    class WithNonExistingLocation {

      /** Given: ID가 999인 로케이션이 존재하지 않음 When: updateLocation() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateLocationCommand();
        var context = adminContext();

        given(locationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> locationService.updateLocation(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteLocation ====================

  @Nested
  @DisplayName("deleteLocation 메서드는")
  class DeleteLocation {

    @Nested
    @DisplayName("존재하는 로케이션을 삭제하면")
    class WithExistingLocation {

      /**
       * Given: ID가 1인 로케이션이 존재하고 재고가 없음 When: deleteLocation() 호출 Then: 로케이션이 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("로케이션을 비활성화한다")
      void deactivatesLocation() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var context = adminContext();

        given(locationRepository.findById(1L)).willReturn(Optional.of(location));
        given(
                inventoryRepository.existsByLocationIdAndQuantityGreaterThan(
                    eq(1L), any(BigDecimal.class)))
            .willReturn(false);

        // when
        locationService.deleteLocation(1L, context);

        // then
        assertThat(location.getActive()).isFalse();
        assertThat(location.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 로케이션을 삭제하면")
    class WithNonExistingLocation {

      /** Given: ID가 999인 로케이션이 존재하지 않음 When: deleteLocation() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(locationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> locationService.deleteLocation(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("재고가 있는 로케이션을 삭제하면")
    class WithExistingInventory {

      /** Given: ID가 1인 로케이션에 재고가 존재함 When: deleteLocation() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var context = adminContext();

        given(locationRepository.findById(1L)).willReturn(Optional.of(location));
        given(
                inventoryRepository.existsByLocationIdAndQuantityGreaterThan(
                    eq(1L), any(BigDecimal.class)))
            .willReturn(true);

        // when & then
        assertThatThrownBy(() -> locationService.deleteLocation(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getLocationInventory ====================

  @Nested
  @DisplayName("getLocationInventory 메서드는")
  class GetLocationInventory {

    /**
     * Given: 로케이션 ID와 컨텍스트가 주어짐 When: getLocationInventory() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long locationId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> locationService.getLocationInventory(locationId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
