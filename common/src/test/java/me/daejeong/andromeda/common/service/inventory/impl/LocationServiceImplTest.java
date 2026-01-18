package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.dto.inventory.CreateLocationCommand;
import me.daejeong.andromeda.common.dto.inventory.LocationSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLocationCommand;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("LocationServiceImpl")
@ExtendWith(MockitoExtension.class)
class LocationServiceImplTest {

  @InjectMocks private LocationServiceImpl locationService;

  @Mock private LocationRepository locationRepository;
  @Mock private InventoryRepository inventoryRepository;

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

  @Nested
  @DisplayName("getLocation 메서드는")
  class GetLocation {

    /**
     * Given: 로케이션 ID와 컨텍스트가 주어짐 When: getLocation() 호출 Then: UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long locationId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> locationService.getLocation(locationId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createLocation 메서드는")
  class CreateLocation {

    /**
     * Given: 생성 커맨드와 컨텍스트가 주어짐 When: createLocation() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command =
          CreateLocationCommand.builder()
              .warehouseId(1L)
              .code("A-01-01-01")
              .name("테스트 로케이션")
              .locationType("STORAGE")
              .build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> locationService.createLocation(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateLocation 메서드는")
  class UpdateLocation {

    /**
     * Given: 로케이션 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateLocation() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long locationId = 1L;
      var command =
          UpdateLocationCommand.builder().name("수정된 로케이션").locationType("PICKING").build();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> locationService.updateLocation(locationId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteLocation 메서드는")
  class DeleteLocation {

    /**
     * Given: 로케이션 ID와 컨텍스트가 주어짐 When: deleteLocation() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long locationId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> locationService.deleteLocation(locationId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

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
