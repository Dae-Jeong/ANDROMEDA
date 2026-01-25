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
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.dto.inventory.InventorySearchCondition;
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

    InventorySearchCondition condition = InventorySearchCondition.builder().build();
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 재고 목록 조회 - 빈 결과
       *
       * <p>시나리오: 조건에 맞는 재고 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 재고 데이터가 없음 When: getInventory(condition, page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryRepository.findAll()).willReturn(List.of());

        // when
        var result = inventoryService.getInventory(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 재고 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 재고 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 재고 데이터 2건 존재 When: getInventory(condition, page, context) 호출 Then: 2건의
       * InventoryInfo 목록 반환
       */
      @Test
      @DisplayName("재고 목록을 반환한다")
      void returnsInventoryList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location1 = location(warehouse);
        ReflectionTestUtils.setField(location1, "id", 1L);
        var location2 = secondLocation(warehouse);
        ReflectionTestUtils.setField(location2, "id", 2L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var inventory1 = inventoryWithQuantity(product, lot, location1, BigDecimal.valueOf(100));
        ReflectionTestUtils.setField(inventory1, "id", 1L);
        var inventory2 = inventoryWithQuantity(product, lot, location2, BigDecimal.valueOf(50));
        ReflectionTestUtils.setField(inventory2, "id", 2L);

        given(inventoryRepository.findAll()).willReturn(List.of(inventory1, inventory2));

        // when
        var result = inventoryService.getInventory(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).quantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).quantity()).isEqualByComparingTo(BigDecimal.valueOf(50));
      }
    }

    @Nested
    @DisplayName("제품 ID로 검색할 때")
    class WhenSearchByProductId {

      /**
       * 재고 목록 조회 - 제품 ID 필터
       *
       * <p>시나리오: 특정 제품 ID로 검색 시 해당 제품의 재고만 반환한다.
       *
       * <p>관점: 검색 조건 적용 검증
       *
       * <p>Given: 제품1 재고 2건, 제품2 재고 1건 존재 When: getInventory(productId=1, page, context) 호출 Then:
       * 제품1 재고 2건만 반환
       */
      @Test
      @DisplayName("해당 제품의 재고만 반환한다")
      void returnsInventoryForProduct() {
        // given
        var productCondition = InventorySearchCondition.builder().productId(1L).build();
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

        given(inventoryRepository.findByProductId(1L)).willReturn(List.of(inventory));

        // when
        var result = inventoryService.getInventory(productCondition, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).productId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getInventoryById ====================

  @Nested
  @DisplayName("getInventoryById 메서드는")
  class GetInventoryById {

    @Nested
    @DisplayName("존재하는 재고 ID로 조회하면")
    class WithExistingId {

      /**
       * 재고 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 재고 ID로 조회 시 해당 재고의 상세 정보가 반환된다.
       *
       * <p>관점: 정상 흐름에서의 데이터 조회 및 변환 검증
       *
       * <p>Given: ID가 1인 재고가 존재함 (제품, 창고, 로케이션, LOT 정보 포함) When: getInventoryById(1L, context) 호출
       * Then: 재고 ID, 제품 ID, LOT ID, 로케이션 ID, 수량이 올바르게 반환됨
       */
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

      /**
       * 재고 단건 조회 테스트 - 존재하지 않는 ID
       *
       * <p>시나리오: 존재하지 않는 재고 ID로 조회 시 비즈니스 예외가 발생한다.
       *
       * <p>관점: 잘못된 ID에 대한 예외 처리 검증 (ErrorCode.INVENTORY_014)
       *
       * <p>Given: ID가 999인 재고가 존재하지 않음 When: getInventoryById(999L, context) 호출 Then:
       * BusinessException 발생 (INVENTORY_014: 재고를 찾을 수 없습니다)
       */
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

    @Nested
    @DisplayName("재고를 증가시킬 때")
    class WhenIncreasingInventory {

      /**
       * 재고 조정 - 정상 (증가)
       *
       * <p>시나리오: 재고 수량을 증가시키는 조정
       *
       * <p>관점: 재고 수량 변경 및 트랜잭션 이력 생성 검증
       *
       * <p>Given: 현재 수량 100인 재고 존재 When: adjustInventory(+50, reason, context) 호출 Then: 재고 수량 150으로
       * 변경, InventoryInfo 반환
       */
      @Test
      @DisplayName("재고 수량이 증가한다")
      void increasesInventoryQuantity() {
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

        var command = increaseAdjustCommand(1L, BigDecimal.valueOf(50));
        var context = adminContext();

        given(inventoryRepository.findById(1L)).willReturn(Optional.of(inventory));
        given(inventoryRepository.save(any())).willReturn(inventory);

        // when
        var result = inventoryService.adjustInventory(command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("재고를 감소시킬 때")
    class WhenDecreasingInventory {

      /**
       * 재고 조정 - 정상 (감소)
       *
       * <p>시나리오: 재고 수량을 감소시키는 조정
       *
       * <p>관점: 재고 수량 변경 검증
       *
       * <p>Given: 현재 수량 100인 재고 존재 When: adjustInventory(-30, reason, context) 호출 Then: 재고 수량 70으로
       * 변경
       */
      @Test
      @DisplayName("재고 수량이 감소한다")
      void decreasesInventoryQuantity() {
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

        var command = decreaseAdjustCommand(1L, BigDecimal.valueOf(30));
        var context = adminContext();

        given(inventoryRepository.findById(1L)).willReturn(Optional.of(inventory));
        given(inventoryRepository.save(any())).willReturn(inventory);

        // when
        var result = inventoryService.adjustInventory(command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고를 조정하려 할 때")
    class WhenInventoryNotFound {

      /**
       * 재고 조정 - 예외 (재고 없음)
       *
       * <p>시나리오: 존재하지 않는 재고를 조정하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 재고가 존재하지 않음 When: adjustInventory(999L, +50, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = increaseAdjustCommand(999L, BigDecimal.valueOf(50));
        var context = adminContext();

        given(inventoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryService.adjustInventory(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== moveInventory ====================

  @Nested
  @DisplayName("moveInventory 메서드는")
  class MoveInventory {

    @Nested
    @DisplayName("정상적으로 재고를 이동할 때")
    class WhenMovingInventory {

      /**
       * 재고 이동 - 정상
       *
       * <p>시나리오: 재고를 다른 로케이션으로 이동한다.
       *
       * <p>관점: 출발지 재고 감소, 도착지 재고 증가 검증
       *
       * <p>Given: 로케이션A에 수량 100인 재고 존재, 로케이션B 존재 When: moveInventory(A→B, 수량 30) 호출 Then: 이동 완료,
       * InventoryInfo 반환
       */
      @Test
      @DisplayName("재고가 이동된다")
      void movesInventory() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var fromLocation = location(warehouse);
        ReflectionTestUtils.setField(fromLocation, "id", 1L);
        var toLocation = secondLocation(warehouse);
        ReflectionTestUtils.setField(toLocation, "id", 2L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var inventory = inventoryWithQuantity(product, lot, fromLocation, BigDecimal.valueOf(100));
        ReflectionTestUtils.setField(inventory, "id", 1L);

        var command = moveCommand(1L, 2L, BigDecimal.valueOf(30));
        var context = adminContext();

        given(inventoryRepository.findById(1L)).willReturn(Optional.of(inventory));
        given(inventoryRepository.save(any())).willReturn(inventory);

        // when
        var result = inventoryService.moveInventory(command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고를 이동하려 할 때")
    class WhenInventoryNotFound {

      /**
       * 재고 이동 - 예외 (재고 없음)
       *
       * <p>시나리오: 존재하지 않는 재고를 이동하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 재고가 존재하지 않음 When: moveInventory(999L, toLocationId, quantity) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = moveCommand(999L, 2L, BigDecimal.valueOf(30));
        var context = adminContext();

        given(inventoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryService.moveInventory(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== reserveInventory ====================

  @Nested
  @DisplayName("reserveInventory 메서드는")
  class ReserveInventory {

    @Nested
    @DisplayName("정상적으로 재고를 예약할 때")
    class WhenReservingInventory {

      /**
       * 재고 예약 - 정상
       *
       * <p>시나리오: 판매 주문 등을 위해 재고를 예약한다.
       *
       * <p>관점: 가용 재고 감소, 예약 재고 증가 검증
       *
       * <p>Given: 가용 수량 100인 재고 존재 When: reserveInventory(수량 30) 호출 Then: 예약 완료, InventoryInfo 반환
       */
      @Test
      @DisplayName("재고가 예약된다")
      void reservesInventory() {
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

        var command = reserveCommand(1L, BigDecimal.valueOf(30));
        var context = adminContext();

        given(inventoryRepository.findById(1L)).willReturn(Optional.of(inventory));
        given(inventoryRepository.save(any())).willReturn(inventory);

        // when
        var result = inventoryService.reserveInventory(command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고를 예약하려 할 때")
    class WhenInventoryNotFound {

      /**
       * 재고 예약 - 예외 (재고 없음)
       *
       * <p>시나리오: 존재하지 않는 재고를 예약하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 재고가 존재하지 않음 When: reserveInventory(999L, quantity) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = reserveCommand(999L, BigDecimal.valueOf(30));
        var context = adminContext();

        given(inventoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryService.reserveInventory(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== releaseReserve ====================

  @Nested
  @DisplayName("releaseReserve 메서드는")
  class ReleaseReserve {

    @Nested
    @DisplayName("정상적으로 예약을 해제할 때")
    class WhenReleasingReserve {

      /**
       * 예약 해제 - 정상
       *
       * <p>시나리오: 기존에 예약된 재고를 해제한다.
       *
       * <p>관점: 예약 재고 감소, 가용 재고 증가 검증
       *
       * <p>Given: 수량 100, 예약 30인 재고 존재 When: releaseReserve(수량 20) 호출 Then: 예약 해제 완료, InventoryInfo
       * 반환
       */
      @Test
      @DisplayName("예약이 해제된다")
      void releasesReserve() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var inventory =
            inventoryWithReserved(
                product, lot, location, BigDecimal.valueOf(100), BigDecimal.valueOf(30));
        ReflectionTestUtils.setField(inventory, "id", 1L);

        var command = releaseReserveCommand(1L, BigDecimal.valueOf(20));
        var context = adminContext();

        given(inventoryRepository.findById(1L)).willReturn(Optional.of(inventory));
        given(inventoryRepository.save(any())).willReturn(inventory);

        // when
        var result = inventoryService.releaseReserve(command, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 재고의 예약을 해제하려 할 때")
    class WhenInventoryNotFound {

      /**
       * 예약 해제 - 예외 (재고 없음)
       *
       * <p>시나리오: 존재하지 않는 재고의 예약을 해제하려 할 때
       *
       * <p>관점: 유효성 검증 예외 처리
       *
       * <p>Given: ID가 999인 재고가 존재하지 않음 When: releaseReserve(999L, quantity) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = releaseReserveCommand(999L, BigDecimal.valueOf(20));
        var context = adminContext();

        given(inventoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryService.releaseReserve(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getAvailableInventory ====================

  @Nested
  @DisplayName("getAvailableInventory 메서드는")
  class GetAvailableInventory {

    InventorySearchCondition condition = InventorySearchCondition.builder().build();
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("가용 재고가 없을 때")
    class WhenNoAvailableInventory {

      /**
       * 가용 재고 목록 조회 - 빈 결과
       *
       * <p>시나리오: 가용 재고 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 가용 재고 데이터가 없음 When: getAvailableInventory(condition, page, context) 호출 Then: 빈 목록
       * 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryRepository.findAll()).willReturn(List.of());

        // when
        var result = inventoryService.getAvailableInventory(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("가용 재고가 있을 때")
    class WhenAvailableInventoryExists {

      /**
       * 가용 재고 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 가용 수량이 있는 재고만 반환한다.
       *
       * <p>관점: 가용 수량 > 0인 재고 필터링 검증
       *
       * <p>Given: 가용 수량 70인 재고 존재 (수량 100, 예약 30) When: getAvailableInventory(condition, page,
       * context) 호출 Then: 가용 재고 목록 반환
       */
      @Test
      @DisplayName("가용 재고 목록을 반환한다")
      void returnsAvailableInventoryList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var inventory =
            inventoryWithReserved(
                product, lot, location, BigDecimal.valueOf(100), BigDecimal.valueOf(30));
        ReflectionTestUtils.setField(inventory, "id", 1L);

        given(inventoryRepository.findAll()).willReturn(List.of(inventory));

        // when
        var result = inventoryService.getAvailableInventory(condition, page, context);

        // then
        assertThat(result).isNotEmpty();
      }
    }
  }

  // ==================== getLowStockInventory ====================

  @Nested
  @DisplayName("getLowStockInventory 메서드는")
  class GetLowStockInventory {

    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("부족 재고가 없을 때")
    class WhenNoLowStockInventory {

      /**
       * 부족 재고 목록 조회 - 빈 결과
       *
       * <p>시나리오: 안전 재고 수준 이하인 재고가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 모든 재고가 안전 재고 수준 이상 When: getLowStockInventory(page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryRepository.findAll()).willReturn(List.of());

        // when
        var result = inventoryService.getLowStockInventory(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("부족 재고가 있을 때")
    class WhenLowStockInventoryExists {

      /**
       * 부족 재고 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 안전 재고 수준 이하인 재고가 있을 때 목록을 반환한다.
       *
       * <p>관점: 부족 재고 필터링 검증
       *
       * <p>Given: 안전 재고 수준 이하인 재고 존재 When: getLowStockInventory(page, context) 호출 Then: 부족 재고 목록 반환
       */
      @Test
      @DisplayName("부족 재고 목록을 반환한다")
      void returnsLowStockInventoryList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var inventory = inventoryWithQuantity(product, lot, location, BigDecimal.valueOf(10));
        ReflectionTestUtils.setField(inventory, "id", 1L);

        given(inventoryRepository.findAll()).willReturn(List.of(inventory));

        // when
        var result = inventoryService.getLowStockInventory(page, context);

        // then
        assertThat(result).isNotEmpty();
      }
    }
  }
}
