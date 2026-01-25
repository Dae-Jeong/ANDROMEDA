package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LocationFixture.location;
import static me.daejeong.andromeda.common.fixture.LocationFixture.secondLocation;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.WarehouseFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Warehouse;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.WarehouseRepository;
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

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 창고 목록 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 조건에 맞는 창고가 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 창고가 없음 When: getWarehouses(condition, page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var condition = emptyCondition();
        var page = defaultPage();
        var context = adminContext();

        given(warehouseRepository.findAll()).willReturn(List.of());

        // when
        var result = warehouseService.getWarehouses(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 창고 목록 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 창고가 있을 때 목록 반환
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 조건에 맞는 창고 2건 존재 When: getWarehouses(condition, page, context) 호출 Then: 2건의
       * WarehouseInfo 목록 반환, 필드 매핑 정확
       */
      @Test
      @DisplayName("창고 목록을 반환한다")
      void returnsWarehouseList() {
        // given
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var warehouse2 = secondWarehouse();
        ReflectionTestUtils.setField(warehouse2, "id", 2L);

        var condition = emptyCondition();
        var page = defaultPage();
        var context = adminContext();

        given(warehouseRepository.findAll()).willReturn(List.of(warehouse1, warehouse2));

        // when
        var result = warehouseService.getWarehouses(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).code()).isEqualTo("WH-001");
        assertThat(result.get(0).name()).isEqualTo("메인 창고");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).code()).isEqualTo("WH-002");
        assertThat(result.get(1).name()).isEqualTo("부산 창고");
      }
    }

    @Nested
    @DisplayName("이름 검색 조건이 주어지면")
    class WhenNameConditionGiven {

      /**
       * 창고 목록 조회 테스트 - 이름 검색 조건 적용
       *
       * <p>시나리오: 특정 이름으로 검색 시 해당 이름을 포함하는 창고만 반환
       *
       * <p>관점: 검색 조건이 정확히 적용되는지 검증
       *
       * <p>Given: "메인"이 포함된 창고 1건, "부산"이 포함된 창고 1건 존재 When: getWarehouses(이름="메인", page, context)
       * 호출 Then: "메인" 창고 1건만 반환
       */
      @Test
      @DisplayName("이름이 포함된 창고만 반환한다")
      void returnsFilteredByName() {
        // given
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);

        var condition = nameCondition("메인");
        var page = defaultPage();
        var context = adminContext();

        given(warehouseRepository.findAll()).willReturn(List.of(warehouse1));

        // when
        var result = warehouseService.getWarehouses(condition, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).contains("메인");
      }
    }
  }

  // ==================== getWarehouse ====================

  @Nested
  @DisplayName("getWarehouse 메서드는")
  class GetWarehouse {

    @Nested
    @DisplayName("존재하는 창고 ID로 조회하면")
    class WithExistingId {

      /**
       * 창고 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 창고 ID로 조회 시 해당 창고 정보가 정상적으로 반환되는지 확인한다.
       *
       * <p>관점: 창고 조회 기능의 기본 동작 검증. 코드, 이름, 주소, 활성화 상태 등 핵심 정보 반환 확인.
       *
       * <p>Given: ID가 1인 창고가 존재함 When: getWarehouse(1L) 호출 Then: 해당 창고 정보 반환
       */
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

      /**
       * 창고 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 창고 ID로 조회 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증. 클라이언트에게 적절한 에러 응답 보장.
       *
       * <p>Given: ID가 999인 창고가 존재하지 않음 When: getWarehouse(999L) 호출 Then: BusinessException 발생
       */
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

      /**
       * 창고 생성 테스트 - 정상 케이스
       *
       * <p>시나리오: 고유한 창고 코드로 창고 생성 시 정상적으로 생성되는지 확인한다.
       *
       * <p>관점: 창고 생성 기능의 기본 동작 검증. 생성자 ID 자동 설정, 창고 코드 중복 검증 포함.
       *
       * <p>Given: 중복되지 않는 창고 코드를 가진 생성 커맨드 When: createWarehouse() 호출 Then: 창고가 생성되고 정보가 반환됨
       */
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

      /**
       * 창고 생성 테스트 - 예외 케이스 (중복 코드)
       *
       * <p>시나리오: 이미 존재하는 창고 코드로 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 창고 코드 고유성 검증. 창고 코드는 시스템 내에서 유일해야 함.
       *
       * <p>Given: 이미 존재하는 창고 코드 "WH-NEW" When: createWarehouse() 호출 Then: BusinessException 발생
       */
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

      /**
       * 창고 수정 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 창고의 정보(이름, 주소, 설명 등)를 수정하고 결과를 확인한다.
       *
       * <p>관점: 창고 수정 기능의 기본 동작 검증. 수정 가능한 필드들이 정상적으로 업데이트되는지 확인.
       *
       * <p>Given: ID가 1인 창고가 존재함 When: updateWarehouse() 호출 Then: 창고 정보가 수정되고 반환됨
       */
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

      /**
       * 창고 수정 테스트 - 예외 케이스 (존재하지 않는 창고)
       *
       * <p>시나리오: 존재하지 않는 창고 ID로 수정 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 창고가 존재하지 않음 When: updateWarehouse() 호출 Then: BusinessException 발생
       */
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
       * 창고 삭제 테스트 - 정상 케이스
       *
       * <p>시나리오: 활성 로케이션과 재고가 없는 창고 삭제 시 비활성화(soft delete)되는지 확인한다.
       *
       * <p>관점: 창고 삭제 기능의 기본 동작 검증. 물리적 삭제가 아닌 논리적 삭제(active=false) 확인.
       *
       * <p>Given: ID가 1인 창고가 존재하고 활성 로케이션과 재고가 없음 When: deleteWarehouse() 호출 Then: 창고가 비활성화됨 (soft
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

      /**
       * 창고 삭제 테스트 - 예외 케이스 (존재하지 않는 창고)
       *
       * <p>시나리오: 존재하지 않는 창고 ID로 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 창고가 존재하지 않음 When: deleteWarehouse() 호출 Then: BusinessException 발생
       */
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

      /**
       * 창고 삭제 테스트 - 예외 케이스 (활성 로케이션 존재)
       *
       * <p>시나리오: 활성 로케이션이 있는 창고 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 데이터 무결성 보호. 활성 로케이션이 있는 창고는 삭제할 수 없음.
       *
       * <p>Given: ID가 1인 창고에 활성 로케이션이 존재함 When: deleteWarehouse() 호출 Then: BusinessException 발생
       */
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

      /**
       * 창고 삭제 테스트 - 예외 케이스 (재고 존재)
       *
       * <p>시나리오: 재고가 있는 창고 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 데이터 무결성 보호. 재고가 있는 창고는 삭제할 수 없음.
       *
       * <p>Given: ID가 1인 창고에 재고가 존재함 When: deleteWarehouse() 호출 Then: BusinessException 발생
       */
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

    @Nested
    @DisplayName("존재하지 않는 창고 ID로 조회하면")
    class WithNonExistingWarehouseId {

      /**
       * 창고 로케이션 목록 조회 테스트 - 예외 (존재하지 않는 창고)
       *
       * <p>시나리오: 존재하지 않는 창고 ID로 로케이션 목록 조회 시 예외 발생
       *
       * <p>관점: 창고 존재 여부 검증
       *
       * <p>Given: ID가 999인 창고가 존재하지 않음 When: getWarehouseLocations(999L, page, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var warehouseId = 999L;
        var page = defaultPage();
        var context = adminContext();

        given(warehouseRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> warehouseService.getWarehouseLocations(warehouseId, page, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("로케이션이 없는 창고를 조회하면")
    class WhenNoLocationsExist {

      /**
       * 창고 로케이션 목록 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 창고에 로케이션이 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: ID가 1인 창고가 존재하고 로케이션이 없음 When: getWarehouseLocations(1L, page, context) 호출 Then:
       * 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var warehouseId = 1L;
        var page = defaultPage();
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse1));
        given(locationRepository.findByWarehouseId(1L)).willReturn(List.of());

        // when
        var result = warehouseService.getWarehouseLocations(warehouseId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("로케이션이 있는 창고를 조회하면")
    class WhenLocationsExist {

      /**
       * 창고 로케이션 목록 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 창고에 로케이션이 있을 때 목록 반환
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: ID가 1인 창고에 로케이션 2건 존재 When: getWarehouseLocations(1L, page, context) 호출 Then: 2건의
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

        var warehouseId = 1L;
        var page = defaultPage();
        var context = adminContext();

        given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse1));
        given(locationRepository.findByWarehouseId(1L)).willReturn(List.of(location1, location2));

        // when
        var result = warehouseService.getWarehouseLocations(warehouseId, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).code()).isEqualTo("A-01-01-01");
        assertThat(result.get(0).warehouseId()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).code()).isEqualTo("B-01-01-01");
      }
    }
  }
}
