package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LocationFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.warehouse;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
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

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 로케이션 목록 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 조건에 맞는 로케이션이 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 로케이션이 없음 When: getLocations(condition, page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var condition = LocationSearchCondition.builder().build();
        var page = defaultPage();
        var context = adminContext();

        given(locationRepository.findAll()).willReturn(List.of());

        // when
        var result = locationService.getLocations(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 로케이션 목록 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 로케이션이 있을 때 목록 반환
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 조건에 맞는 로케이션 2건 존재 When: getLocations(condition, page, context) 호출 Then: 2건의
       * LocationInfo 목록 반환, 필드 매핑 정확
       */
      @Test
      @DisplayName("로케이션 목록을 반환한다")
      void returnsLocationList() {
        // given
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var location1 = location(warehouse1);
        ReflectionTestUtils.setField(location1, "id", 1L);
        var location2 = secondLocation(warehouse1);
        ReflectionTestUtils.setField(location2, "id", 2L);

        var condition = LocationSearchCondition.builder().build();
        var page = defaultPage();
        var context = adminContext();

        given(locationRepository.findAll()).willReturn(List.of(location1, location2));

        // when
        var result = locationService.getLocations(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).code()).isEqualTo("A-01-01-01");
        assertThat(result.get(0).locationType()).isEqualTo("STORAGE");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).code()).isEqualTo("B-01-01-01");
      }
    }

    @Nested
    @DisplayName("창고 ID 검색 조건이 주어지면")
    class WhenWarehouseConditionGiven {

      /**
       * 로케이션 목록 조회 테스트 - 창고 ID 검색 조건 적용
       *
       * <p>시나리오: 특정 창고 ID로 검색 시 해당 창고의 로케이션만 반환
       *
       * <p>관점: 검색 조건이 정확히 적용되는지 검증
       *
       * <p>Given: 창고 1의 로케이션 1건 존재 When: getLocations(창고ID=1, page, context) 호출 Then: 창고 1의 로케이션
       * 1건만 반환
       */
      @Test
      @DisplayName("해당 창고의 로케이션만 반환한다")
      void returnsFilteredByWarehouseId() {
        // given
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var location1 = location(warehouse1);
        ReflectionTestUtils.setField(location1, "id", 1L);

        var condition = warehouseCondition(1L);
        var page = defaultPage();
        var context = adminContext();

        given(locationRepository.findByWarehouseId(1L)).willReturn(List.of(location1));

        // when
        var result = locationService.getLocations(condition, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).warehouseId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getLocation ====================

  @Nested
  @DisplayName("getLocation 메서드는")
  class GetLocation {

    @Nested
    @DisplayName("존재하는 로케이션 ID로 조회하면")
    class WithExistingId {

      /**
       * 로케이션 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 로케이션 ID로 조회 시 해당 로케이션 정보가 정상적으로 반환되는지 확인한다.
       *
       * <p>관점: 로케이션 조회 기능의 기본 동작 검증. 코드, 유형, 창고 ID, 활성화 상태 등 핵심 정보 반환 확인.
       *
       * <p>Given: ID가 1인 로케이션이 존재함 When: getLocation(1L) 호출 Then: 해당 로케이션 정보 반환
       */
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

      /**
       * 로케이션 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 로케이션 ID로 조회 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증. 클라이언트에게 적절한 에러 응답 보장.
       *
       * <p>Given: ID가 999인 로케이션이 존재하지 않음 When: getLocation(999L) 호출 Then: BusinessException 발생
       */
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
       * 로케이션 생성 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 창고 ID와 고유한 로케이션 코드로 로케이션 생성 시 정상적으로 생성되는지 확인한다.
       *
       * <p>관점: 로케이션 생성 기능의 기본 동작 검증. 생성자 ID 자동 설정, 창고 내 로케이션 코드 중복 검증 포함.
       *
       * <p>Given: 존재하는 창고와 중복되지 않는 로케이션 코드를 가진 생성 커맨드 When: createLocation() 호출 Then: 로케이션이 생성되고
       * 정보가 반환됨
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

      /**
       * 로케이션 생성 테스트 - 예외 케이스 (존재하지 않는 창고)
       *
       * <p>시나리오: 존재하지 않는 창고 ID로 로케이션 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 창고 존재 여부 검증. 로케이션은 반드시 유효한 창고에 연결되어야 함.
       *
       * <p>Given: 존재하지 않는 창고 ID 999 When: createLocation() 호출 Then: BusinessException 발생
       */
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

      /**
       * 로케이션 생성 테스트 - 예외 케이스 (중복 코드)
       *
       * <p>시나리오: 동일 창고 내에서 이미 존재하는 로케이션 코드로 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 로케이션 코드 고유성 검증. 동일 창고 내에서 로케이션 코드는 유일해야 함.
       *
       * <p>Given: 창고 내에서 이미 존재하는 로케이션 코드 When: createLocation() 호출 Then: BusinessException 발생
       */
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

      /**
       * 로케이션 수정 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 로케이션의 정보(이름, 구역, 유형 등)를 수정하고 결과를 확인한다.
       *
       * <p>관점: 로케이션 수정 기능의 기본 동작 검증. 수정 가능한 필드들이 정상적으로 업데이트되는지 확인.
       *
       * <p>Given: ID가 1인 로케이션이 존재함 When: updateLocation() 호출 Then: 로케이션 정보가 수정되고 반환됨
       */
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

      /**
       * 로케이션 수정 테스트 - 예외 케이스 (존재하지 않는 로케이션)
       *
       * <p>시나리오: 존재하지 않는 로케이션 ID로 수정 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 로케이션이 존재하지 않음 When: updateLocation() 호출 Then: BusinessException 발생
       */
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
       * 로케이션 삭제 테스트 - 정상 케이스
       *
       * <p>시나리오: 재고가 없는 로케이션 삭제 시 비활성화(soft delete)되는지 확인한다.
       *
       * <p>관점: 로케이션 삭제 기능의 기본 동작 검증. 물리적 삭제가 아닌 논리적 삭제(active=false) 확인.
       *
       * <p>Given: ID가 1인 로케이션이 존재하고 재고가 없음 When: deleteLocation() 호출 Then: 로케이션이 비활성화됨 (soft
       * delete)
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

      /**
       * 로케이션 삭제 테스트 - 예외 케이스 (존재하지 않는 로케이션)
       *
       * <p>시나리오: 존재하지 않는 로케이션 ID로 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 로케이션이 존재하지 않음 When: deleteLocation() 호출 Then: BusinessException 발생
       */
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

      /**
       * 로케이션 삭제 테스트 - 예외 케이스 (재고 존재)
       *
       * <p>시나리오: 재고가 있는 로케이션 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 데이터 무결성 보호. 재고가 있는 로케이션은 삭제할 수 없음.
       *
       * <p>Given: ID가 1인 로케이션에 재고가 존재함 When: deleteLocation() 호출 Then: BusinessException 발생
       */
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
     * 로케이션 재고 조회 테스트 - 미구현 상태 확인
     *
     * <p>시나리오: 로케이션 재고 조회 기능이 아직 구현되지 않은 상태에서 호출 시 예외 발생을 확인한다.
     *
     * <p>관점: 미구현 메서드에 대한 방어적 동작 검증. 향후 특정 로케이션의 재고 현황 조회 기능 구현 예정.
     *
     * <p>Given: 로케이션 ID와 컨텍스트가 주어짐 When: getLocationInventory() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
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
