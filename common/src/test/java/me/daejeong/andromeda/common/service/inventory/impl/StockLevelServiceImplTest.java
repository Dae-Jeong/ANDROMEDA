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
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.StockLevel;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.LocationRepository;
import me.daejeong.andromeda.common.repository.inventory.StockLevelRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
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

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 재고 수준 목록 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 조건에 맞는 재고 수준이 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 재고 수준이 없음 When: getStockLevels(condition, page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var condition = StockLevelSearchCondition.builder().build();
        var page = defaultPage();
        var context = adminContext();

        given(stockLevelRepository.findAll()).willReturn(List.of());

        // when
        var result = stockLevelService.getStockLevels(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 재고 수준 목록 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 재고 수준이 있을 때 목록 반환
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 조건에 맞는 재고 수준 2건 존재 When: getStockLevels(condition, page, context) 호출 Then: 2건의
       * StockLevelInfo 목록 반환, 필드 매핑 정확
       */
      @Test
      @DisplayName("재고 수준 목록을 반환한다")
      void returnsStockLevelList() {
        // given
        var product1 = product();
        ReflectionTestUtils.setField(product1, "id", 1L);
        var product2 = secondProduct();
        ReflectionTestUtils.setField(product2, "id", 2L);
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var location1 = location(warehouse1);
        ReflectionTestUtils.setField(location1, "id", 1L);
        var stockLevel1 = stockLevel(product1, location1);
        ReflectionTestUtils.setField(stockLevel1, "id", 1L);
        var stockLevel2 = stockLevel(product2, location1);
        ReflectionTestUtils.setField(stockLevel2, "id", 2L);

        var condition = StockLevelSearchCondition.builder().build();
        var page = defaultPage();
        var context = adminContext();

        given(stockLevelRepository.findAll()).willReturn(List.of(stockLevel1, stockLevel2));

        // when
        var result = stockLevelService.getStockLevels(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).productId()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).productId()).isEqualTo(2L);
      }
    }
  }

  // ==================== getStockLevel ====================

  @Nested
  @DisplayName("getStockLevel 메서드는")
  class GetStockLevel {

    @Nested
    @DisplayName("존재하는 재고 수준 ID로 조회하면")
    class WithExistingId {

      /**
       * 재고 수준 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 재고 수준 ID로 조회 시 해당 재고 수준 정보가 정상적으로 반환되는지 확인한다.
       *
       * <p>관점: 재고 수준 조회 기능의 기본 동작 검증. 제품 ID, 로케이션 ID, 최소/최대 수량, 재주문점 등 핵심 정보 반환 확인.
       *
       * <p>Given: ID가 1인 재고 수준이 존재함 When: getStockLevel(1L) 호출 Then: 해당 재고 수준 정보 반환
       */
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

      /**
       * 재고 수준 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 재고 수준 ID로 조회 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증. 클라이언트에게 적절한 에러 응답 보장.
       *
       * <p>Given: ID가 999인 재고 수준이 존재하지 않음 When: getStockLevel(999L) 호출 Then: BusinessException 발생
       */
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
       * 재고 수준 생성 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 제품과 로케이션 조합으로 재고 수준 생성 시 정상적으로 생성되는지 확인한다.
       *
       * <p>관점: 재고 수준 생성 기능의 기본 동작 검증. 생성자 ID 자동 설정, 제품-로케이션 조합 중복 검증 포함.
       *
       * <p>Given: 존재하는 제품, 로케이션과 중복되지 않는 조합의 생성 커맨드 When: createStockLevel() 호출 Then: 재고 수준이 생성되고
       * 정보가 반환됨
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

        given(productRepository.findByIdAndActiveTrue(1L)).willReturn(Optional.of(product));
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

      /**
       * 재고 수준 생성 테스트 - 예외 케이스 (존재하지 않는 제품)
       *
       * <p>시나리오: 존재하지 않는 제품 ID로 재고 수준 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 제품 존재 여부 검증. 재고 수준은 반드시 유효한 제품에 연결되어야 함.
       *
       * <p>Given: 존재하지 않는 제품 ID 999 When: createStockLevel() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createStockLevelCommand(999L, 1L);
        var context = adminContext();

        given(productRepository.findByIdAndActiveTrue(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.createStockLevel(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 로케이션 ID로 호출하면")
    class WithNonExistingLocation {

      /**
       * 재고 수준 생성 테스트 - 예외 케이스 (존재하지 않는 로케이션)
       *
       * <p>시나리오: 존재하지 않는 로케이션 ID로 재고 수준 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 로케이션 존재 여부 검증. 재고 수준은 반드시 유효한 로케이션에 연결되어야 함.
       *
       * <p>Given: 존재하지 않는 로케이션 ID 999 When: createStockLevel() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createStockLevelCommand(1L, 999L);
        var context = adminContext();

        given(productRepository.findByIdAndActiveTrue(1L)).willReturn(Optional.of(product));
        given(locationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.createStockLevel(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이미 존재하는 제품-로케이션 조합으로 호출하면")
    class WithDuplicateProductLocation {

      /**
       * 재고 수준 생성 테스트 - 예외 케이스 (중복 제품-로케이션 조합)
       *
       * <p>시나리오: 이미 존재하는 제품-로케이션 조합으로 재고 수준 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 제품-로케이션 조합 고유성 검증. 동일 조합에 대해 하나의 재고 수준만 존재해야 함.
       *
       * <p>Given: 이미 존재하는 제품-로케이션 조합 When: createStockLevel() 호출 Then: BusinessException 발생
       */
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

        given(productRepository.findByIdAndActiveTrue(1L)).willReturn(Optional.of(product));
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

      /**
       * 재고 수준 수정 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 재고 수준의 정보(최소/최대 수량, 재주문점, 보충 전략 등)를 수정하고 결과를 확인한다.
       *
       * <p>관점: 재고 수준 수정 기능의 기본 동작 검증. 수정 가능한 필드들이 정상적으로 업데이트되는지 확인.
       *
       * <p>Given: ID가 1인 재고 수준이 존재함 When: updateStockLevel() 호출 Then: 재고 수준 정보가 수정되고 반환됨
       */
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

      /**
       * 재고 수준 수정 테스트 - 예외 케이스 (존재하지 않는 재고 수준)
       *
       * <p>시나리오: 존재하지 않는 재고 수준 ID로 수정 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 재고 수준이 존재하지 않음 When: updateStockLevel() 호출 Then: BusinessException 발생
       */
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

      /**
       * 재고 수준 삭제 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 재고 수준 삭제 시 비활성화(soft delete)되는지 확인한다.
       *
       * <p>관점: 재고 수준 삭제 기능의 기본 동작 검증. 물리적 삭제가 아닌 논리적 삭제(active=false) 확인.
       *
       * <p>Given: ID가 1인 재고 수준이 존재함 When: deleteStockLevel() 호출 Then: 재고 수준이 비활성화됨 (soft delete)
       */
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

      /**
       * 재고 수준 삭제 테스트 - 예외 케이스 (존재하지 않는 재고 수준)
       *
       * <p>시나리오: 존재하지 않는 재고 수준 ID로 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 재고 수준이 존재하지 않음 When: deleteStockLevel() 호출 Then: BusinessException 발생
       */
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

    @Nested
    @DisplayName("존재하지 않는 재고 수준 ID로 조회하면")
    class WithNonExistingStockLevelId {

      /**
       * 재고 수준 이력 조회 테스트 - 예외 (존재하지 않는 재고 수준)
       *
       * <p>시나리오: 존재하지 않는 재고 수준 ID로 이력 조회 시 예외 발생
       *
       * <p>관점: 재고 수준 존재 여부 검증
       *
       * <p>Given: ID가 999인 재고 수준이 존재하지 않음 When: getStockLevelHistory(999L, page, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var id = 999L;
        var page = defaultPage();
        var context = adminContext();

        given(stockLevelRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> stockLevelService.getStockLevelHistory(id, page, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이력이 없는 재고 수준을 조회하면")
    class WhenNoHistoryExists {

      /**
       * 재고 수준 이력 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 재고 수준에 이력이 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: ID가 1인 재고 수준이 존재하고 이력이 없음 When: getStockLevelHistory(1L, page, context) 호출 Then:
       * 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var location1 = location(warehouse1);
        ReflectionTestUtils.setField(location1, "id", 1L);
        var stockLevel1 = stockLevel(product, location1);
        ReflectionTestUtils.setField(stockLevel1, "id", 1L);
        var id = 1L;
        var page = defaultPage();
        var context = adminContext();

        given(stockLevelRepository.findById(1L)).willReturn(Optional.of(stockLevel1));

        // when
        var result = stockLevelService.getStockLevelHistory(id, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== getReorderNeededStockLevels ====================

  @Nested
  @DisplayName("getReorderNeededStockLevels 메서드는")
  class GetReorderNeededStockLevels {

    @Nested
    @DisplayName("재주문 필요 재고 수준이 없을 때")
    class WhenNoReorderNeeded {

      /**
       * 재주문 필요 재고 수준 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 재주문 필요 재고 수준이 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 재주문 필요 재고 수준이 없음 When: getReorderNeededStockLevels(page, context) 호출 Then: 빈 목록
       * 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var page = defaultPage();
        var context = adminContext();

        given(stockLevelRepository.findReorderNeeded()).willReturn(List.of());

        // when
        var result = stockLevelService.getReorderNeededStockLevels(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("재주문 필요 재고 수준이 있을 때")
    class WhenReorderNeededExists {

      /**
       * 재주문 필요 재고 수준 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 재주문 필요 재고 수준이 있을 때 목록 반환
       *
       * <p>관점: 재주문점 이하 필터링 및 Info 변환 검증
       *
       * <p>Given: 재주문 필요 재고 수준 2건 존재 When: getReorderNeededStockLevels(page, context) 호출 Then: 2건의
       * StockLevelInfo 목록 반환
       */
      @Test
      @DisplayName("재주문 필요 재고 수준 목록을 반환한다")
      void returnsReorderNeededStockLevels() {
        // given
        var product1 = product();
        ReflectionTestUtils.setField(product1, "id", 1L);
        var product2 = secondProduct();
        ReflectionTestUtils.setField(product2, "id", 2L);
        var warehouse1 = warehouse();
        ReflectionTestUtils.setField(warehouse1, "id", 1L);
        var location1 = location(warehouse1);
        ReflectionTestUtils.setField(location1, "id", 1L);
        var stockLevel1 = stockLevel(product1, location1);
        ReflectionTestUtils.setField(stockLevel1, "id", 1L);
        var stockLevel2 = stockLevel(product2, location1);
        ReflectionTestUtils.setField(stockLevel2, "id", 2L);

        var page = defaultPage();
        var context = adminContext();

        given(stockLevelRepository.findReorderNeeded())
            .willReturn(List.of(stockLevel1, stockLevel2));

        // when
        var result = stockLevelService.getReorderNeededStockLevels(page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
    }
  }
}
