package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LotFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.repository.inventory.LotRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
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

@DisplayName("LotServiceImpl")
@ExtendWith(MockitoExtension.class)
class LotServiceImplTest {

  @InjectMocks private LotServiceImpl lotService;

  @Mock private LotRepository lotRepository;
  @Mock private ProductRepository productRepository;
  @Mock private SupplierRepository supplierRepository;
  @Mock private InventoryRepository inventoryRepository;
  @Mock private InventoryTransactionRepository inventoryTransactionRepository;

  // ==================== getLots ====================

  @Nested
  @DisplayName("getLots 메서드는")
  class GetLots {

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * LOT 목록 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 조건에 맞는 LOT가 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 LOT가 없음 When: getLots(condition, page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var condition = emptyCondition();
        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findAll()).willReturn(List.of());

        // when
        var result = lotService.getLots(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * LOT 목록 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 LOT가 있을 때 목록 반환
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 조건에 맞는 LOT 2건 존재 When: getLots(condition, page, context) 호출 Then: 2건의 LotInfo 목록
       * 반환, 필드 매핑 정확
       */
      @Test
      @DisplayName("LOT 목록을 반환한다")
      void returnsLotList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot1 = lot(product);
        ReflectionTestUtils.setField(lot1, "id", 1L);
        var lot2 = secondLot(product);
        ReflectionTestUtils.setField(lot2, "id", 2L);

        var condition = emptyCondition();
        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findAll()).willReturn(List.of(lot1, lot2));

        // when
        var result = lotService.getLots(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).lotNumber()).isEqualTo("LOT-20241010-001");
        assertThat(result.get(0).productId()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).lotNumber()).isEqualTo("LOT-20241010-002");
      }
    }

    @Nested
    @DisplayName("제품 ID 검색 조건이 주어지면")
    class WhenProductConditionGiven {

      /**
       * LOT 목록 조회 테스트 - 제품 ID 검색 조건 적용
       *
       * <p>시나리오: 특정 제품 ID로 검색 시 해당 제품의 LOT만 반환
       *
       * <p>관점: 검색 조건이 정확히 적용되는지 검증
       *
       * <p>Given: 제품 1의 LOT 1건 존재 When: getLots(제품ID=1, page, context) 호출 Then: 제품 1의 LOT 1건만 반환
       */
      @Test
      @DisplayName("해당 제품의 LOT만 반환한다")
      void returnsFilteredByProductId() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot1 = lot(product);
        ReflectionTestUtils.setField(lot1, "id", 1L);

        var condition = productCondition(1L);
        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findByProductId(1L)).willReturn(List.of(lot1));

        // when
        var result = lotService.getLots(condition, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).productId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getLot ====================

  @Nested
  @DisplayName("getLot 메서드는")
  class GetLot {

    @Nested
    @DisplayName("존재하는 LOT ID로 조회하면")
    class WithExistingId {

      /**
       * LOT 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 LOT ID로 조회 시 해당 LOT 정보가 정상적으로 반환되는지 확인한다.
       *
       * <p>관점: LOT 조회 기능의 기본 동작 검증. LOT 번호, 제품 ID, 활성화 상태 등 핵심 정보 반환 확인.
       *
       * <p>Given: ID가 1인 LOT가 존재함 When: getLot(1L) 호출 Then: 해당 LOT 정보 반환
       */
      @Test
      @DisplayName("LOT 정보를 반환한다")
      void returnsLotInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var context = adminContext();
        given(lotRepository.findById(1L)).willReturn(Optional.of(lot));

        // when
        var result = lotService.getLot(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.lotNumber()).isEqualTo("LOT-20241010-001");
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.active()).isTrue();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 LOT ID로 조회하면")
    class WithNonExistingId {

      /**
       * LOT 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 LOT ID로 조회 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증. 클라이언트에게 적절한 에러 응답 보장.
       *
       * <p>Given: ID가 999인 LOT가 존재하지 않음 When: getLot(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(lotRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.getLot(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createLot ====================

  @Nested
  @DisplayName("createLot 메서드는")
  class CreateLot {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * LOT 생성 테스트 - 정상 케이스
       *
       * <p>시나리오: 유효한 제품 ID와 고유한 LOT 번호로 LOT 생성 시 정상적으로 생성되는지 확인한다.
       *
       * <p>관점: LOT 생성 기능의 기본 동작 검증. 생성자 ID 자동 설정, LOT 번호 중복 검증 포함.
       *
       * <p>Given: 존재하는 제품과 중복되지 않는 LOT 번호를 가진 생성 커맨드 When: createLot() 호출 Then: LOT가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("LOT를 생성하고 정보를 반환한다")
      void createsAndReturnsLotInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createLotCommand(1L);
        var context = adminContext();

        given(productRepository.findByIdAndActiveTrue(1L)).willReturn(Optional.of(product));
        given(lotRepository.existsByLotNumber(command.lotNumber())).willReturn(false);
        given(lotRepository.save(any(Lot.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Lot.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = lotService.createLot(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.lotNumber()).isEqualTo(command.lotNumber());
        assertThat(result.productId()).isEqualTo(1L);

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Lot.class);
        then(lotRepository).should().save(captor.capture());
        var savedLot = captor.getValue();
        assertThat(savedLot.getLotNumber()).isEqualTo(command.lotNumber());
        assertThat(savedLot.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 제품 ID로 호출하면")
    class WithNonExistingProduct {

      /**
       * LOT 생성 테스트 - 예외 케이스 (존재하지 않는 제품)
       *
       * <p>시나리오: 존재하지 않는 제품 ID로 LOT 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 제품 존재 여부 검증. LOT는 반드시 유효한 제품에 연결되어야 함.
       *
       * <p>Given: 존재하지 않는 제품 ID 999 When: createLot() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createLotCommand(999L);
        var context = adminContext();

        given(productRepository.findByIdAndActiveTrue(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.createLot(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이미 존재하는 LOT 번호로 호출하면")
    class WithDuplicateLotNumber {

      /**
       * LOT 생성 테스트 - 예외 케이스 (중복 LOT 번호)
       *
       * <p>시나리오: 이미 존재하는 LOT 번호로 LOT 생성 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: LOT 번호 고유성 검증. LOT 번호는 시스템 내에서 유일해야 함.
       *
       * <p>Given: 이미 존재하는 LOT 번호 When: createLot() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createLotCommand(1L);
        var context = adminContext();

        given(productRepository.findByIdAndActiveTrue(1L)).willReturn(Optional.of(product));
        given(lotRepository.existsByLotNumber(command.lotNumber())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> lotService.createLot(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateLot ====================

  @Nested
  @DisplayName("updateLot 메서드는")
  class UpdateLot {

    @Nested
    @DisplayName("존재하는 LOT를 수정하면")
    class WithExistingLot {

      /**
       * LOT 수정 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 LOT의 정보(유효기간, 메모 등)를 수정하고 결과를 확인한다.
       *
       * <p>관점: LOT 수정 기능의 기본 동작 검증. 수정 가능한 필드들이 정상적으로 업데이트되는지 확인.
       *
       * <p>Given: ID가 1인 LOT가 존재함 When: updateLot() 호출 Then: LOT 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 LOT 정보를 반환한다")
      void updatesAndReturnsLotInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var command = updateLotCommand();
        var context = adminContext();

        given(lotRepository.findById(1L)).willReturn(Optional.of(lot));

        // when
        var result = lotService.updateLot(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.expirationDate()).isEqualTo(command.expirationDate());
        assertThat(result.notes()).isEqualTo(command.notes());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 LOT를 수정하면")
    class WithNonExistingLot {

      /**
       * LOT 수정 테스트 - 예외 케이스 (존재하지 않는 LOT)
       *
       * <p>시나리오: 존재하지 않는 LOT ID로 수정 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 LOT가 존재하지 않음 When: updateLot() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateLotCommand();
        var context = adminContext();

        given(lotRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.updateLot(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteLot ====================

  @Nested
  @DisplayName("deleteLot 메서드는")
  class DeleteLot {

    @Nested
    @DisplayName("존재하는 LOT를 삭제하면")
    class WithExistingLot {

      /**
       * LOT 삭제 테스트 - 정상 케이스
       *
       * <p>시나리오: 재고가 없는 LOT 삭제 시 비활성화(soft delete)되는지 확인한다.
       *
       * <p>관점: LOT 삭제 기능의 기본 동작 검증. 물리적 삭제가 아닌 논리적 삭제(active=false) 확인.
       *
       * <p>Given: ID가 1인 LOT가 존재하고 재고가 없음 When: deleteLot() 호출 Then: LOT가 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("LOT를 비활성화한다")
      void deactivatesLot() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var context = adminContext();

        given(lotRepository.findById(1L)).willReturn(Optional.of(lot));
        given(inventoryRepository.existsByLotId(1L)).willReturn(false);

        // when
        lotService.deleteLot(1L, context);

        // then
        assertThat(lot.getActive()).isFalse();
        assertThat(lot.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 LOT를 삭제하면")
    class WithNonExistingLot {

      /**
       * LOT 삭제 테스트 - 예외 케이스 (존재하지 않는 LOT)
       *
       * <p>시나리오: 존재하지 않는 LOT ID로 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증.
       *
       * <p>Given: ID가 999인 LOT가 존재하지 않음 When: deleteLot() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(lotRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.deleteLot(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("재고가 있는 LOT를 삭제하면")
    class WithExistingInventory {

      /**
       * LOT 삭제 테스트 - 예외 케이스 (재고 존재)
       *
       * <p>시나리오: 재고가 있는 LOT 삭제 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 데이터 무결성 보호. 재고가 있는 LOT는 삭제할 수 없음.
       *
       * <p>Given: ID가 1인 LOT에 재고가 존재함 When: deleteLot() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var context = adminContext();

        given(lotRepository.findById(1L)).willReturn(Optional.of(lot));
        given(inventoryRepository.existsByLotId(1L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> lotService.deleteLot(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getLotInventory ====================

  @Nested
  @DisplayName("getLotInventory 메서드는")
  class GetLotInventory {

    @Nested
    @DisplayName("존재하지 않는 LOT ID로 조회하면")
    class WithNonExistingLotId {

      /**
       * LOT 재고 현황 조회 테스트 - 예외 (존재하지 않는 LOT)
       *
       * <p>시나리오: 존재하지 않는 LOT ID로 재고 현황 조회 시 예외 발생
       *
       * <p>관점: LOT 존재 여부 검증
       *
       * <p>Given: ID가 999인 LOT가 존재하지 않음 When: getLotInventory(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var lotId = 999L;
        var context = adminContext();

        given(lotRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.getLotInventory(lotId, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("재고가 없는 LOT를 조회하면")
    class WhenNoInventoryExists {

      /**
       * LOT 재고 현황 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: LOT에 재고가 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: ID가 1인 LOT가 존재하고 재고가 없음 When: getLotInventory(1L, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot1 = lot(product);
        ReflectionTestUtils.setField(lot1, "id", 1L);
        var lotId = 1L;
        var context = adminContext();

        given(lotRepository.findById(1L)).willReturn(Optional.of(lot1));
        given(inventoryRepository.findByLotId(1L)).willReturn(List.of());

        // when
        var result = lotService.getLotInventory(lotId, context);

        // then
        assertThat(result).isNotNull();
        assertThat(result.locations()).isEmpty();
      }
    }
  }

  // ==================== getLotTransactions ====================

  @Nested
  @DisplayName("getLotTransactions 메서드는")
  class GetLotTransactions {

    @Nested
    @DisplayName("존재하지 않는 LOT ID로 조회하면")
    class WithNonExistingLotId {

      /**
       * LOT 거래 이력 조회 테스트 - 예외 (존재하지 않는 LOT)
       *
       * <p>시나리오: 존재하지 않는 LOT ID로 거래 이력 조회 시 예외 발생
       *
       * <p>관점: LOT 존재 여부 검증
       *
       * <p>Given: ID가 999인 LOT가 존재하지 않음 When: getLotTransactions(999L, page, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var lotId = 999L;
        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.getLotTransactions(lotId, page, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("거래 이력이 없는 LOT를 조회하면")
    class WhenNoTransactionsExist {

      /**
       * LOT 거래 이력 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: LOT에 거래 이력이 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: ID가 1인 LOT가 존재하고 거래 이력이 없음 When: getLotTransactions(1L, page, context) 호출 Then: 빈
       * 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot1 = lot(product);
        ReflectionTestUtils.setField(lot1, "id", 1L);
        var lotId = 1L;
        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findById(1L)).willReturn(Optional.of(lot1));
        given(inventoryTransactionRepository.findByLotId(1L)).willReturn(List.of());

        // when
        var result = lotService.getLotTransactions(lotId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== getExpiringSoonLots ====================

  @Nested
  @DisplayName("getExpiringSoonLots 메서드는")
  class GetExpiringSoonLots {

    @Nested
    @DisplayName("만료 임박 LOT가 없을 때")
    class WhenNoExpiringSoonLots {

      /**
       * 만료 임박 LOT 조회 테스트 - 정상 (빈 결과)
       *
       * <p>시나리오: 만료 임박 LOT가 없을 때 빈 목록 반환
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 만료 임박 LOT가 없음 When: getExpiringSoonLots(page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findByExpirationDateBefore(any(LocalDate.class))).willReturn(List.of());

        // when
        var result = lotService.getExpiringSoonLots(page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("만료 임박 LOT가 있을 때")
    class WhenExpiringSoonLotsExist {

      /**
       * 만료 임박 LOT 조회 테스트 - 정상 (결과 있음)
       *
       * <p>시나리오: 만료 임박 LOT가 있을 때 목록 반환
       *
       * <p>관점: 유효기간 기준 필터링 및 Info 변환 검증
       *
       * <p>Given: 만료 임박 LOT 2건 존재 When: getExpiringSoonLots(page, context) 호출 Then: 2건의 LotInfo 목록
       * 반환
       */
      @Test
      @DisplayName("만료 임박 LOT 목록을 반환한다")
      void returnsExpiringSoonLots() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var lot1 = lot(product);
        ReflectionTestUtils.setField(lot1, "id", 1L);
        var lot2 = secondLot(product);
        ReflectionTestUtils.setField(lot2, "id", 2L);

        var page = defaultPage();
        var context = adminContext();

        given(lotRepository.findByExpirationDateBefore(any(LocalDate.class)))
            .willReturn(List.of(lot1, lot2));

        // when
        var result = lotService.getExpiringSoonLots(page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(1).id()).isEqualTo(2L);
      }
    }
  }
}
