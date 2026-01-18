package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;

import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("WarehouseServiceImpl")
@ExtendWith(MockitoExtension.class)
class WarehouseServiceImplTest {

  @InjectMocks private WarehouseServiceImpl warehouseService;

  @Mock private WarehouseRepository warehouseRepository;
  @Mock private LocationRepository locationRepository;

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

  @Nested
  @DisplayName("getWarehouse 메서드는")
  class GetWarehouse {

    /**
     * Given: 창고 ID와 컨텍스트가 주어짐 When: getWarehouse() 호출 Then: UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long warehouseId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> warehouseService.getWarehouse(warehouseId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("createWarehouse 메서드는")
  class CreateWarehouse {

    /**
     * Given: 창고 생성 커맨드와 컨텍스트가 주어짐 When: createWarehouse() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var command = createWarehouseCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> warehouseService.createWarehouse(command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("updateWarehouse 메서드는")
  class UpdateWarehouse {

    /**
     * Given: 창고 ID, 수정 커맨드, 컨텍스트가 주어짐 When: updateWarehouse() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long warehouseId = 1L;
      var command = updateWarehouseCommand();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> warehouseService.updateWarehouse(warehouseId, command, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  @Nested
  @DisplayName("deleteWarehouse 메서드는")
  class DeleteWarehouse {

    /**
     * Given: 창고 ID와 컨텍스트가 주어짐 When: deleteWarehouse() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long warehouseId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> warehouseService.deleteWarehouse(warehouseId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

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
