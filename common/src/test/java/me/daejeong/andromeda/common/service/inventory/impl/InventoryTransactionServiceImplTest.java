package me.daejeong.andromeda.common.service.inventory.impl;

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
import me.daejeong.andromeda.common.domain.inventory.InventoryTransaction;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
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

@DisplayName("InventoryTransactionServiceImpl")
@ExtendWith(MockitoExtension.class)
class InventoryTransactionServiceImplTest {

  @InjectMocks private InventoryTransactionServiceImpl inventoryTransactionService;

  @Mock private InventoryTransactionRepository inventoryTransactionRepository;

  // ==================== getTransactions ====================

  @Nested
  @DisplayName("getTransactions 메서드는")
  class GetTransactions {

    InventoryTransactionSearchCondition condition =
        InventoryTransactionSearchCondition.builder().build();
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("조건에 맞는 데이터가 없을 때")
    class WhenNoDataMatches {

      /**
       * 재고 거래 목록 조회 - 빈 결과
       *
       * <p>시나리오: 조건에 맞는 거래 데이터가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 조건에 맞는 거래 데이터가 없음 When: getTransactions(condition, page, context) 호출 Then: 빈 목록
       * 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryTransactionRepository.findAll()).willReturn(List.of());

        // when
        var result = inventoryTransactionService.getTransactions(condition, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("조건에 맞는 데이터가 있을 때")
    class WhenDataExists {

      /**
       * 재고 거래 목록 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 조건에 맞는 거래 데이터가 있을 때 목록을 반환한다.
       *
       * <p>관점: 데이터 조회 및 Info 변환 검증
       *
       * <p>Given: 거래 데이터 2건 존재 When: getTransactions(condition, page, context) 호출 Then: 2건의
       * InventoryTransactionInfo 목록 반환
       */
      @Test
      @DisplayName("거래 목록을 반환한다")
      void returnsTransactionList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var transaction1 =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction1, "id", 1L);

        var transaction2 =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("OUTBOUND")
                .quantityChange(BigDecimal.valueOf(-30))
                .quantityAfter(BigDecimal.valueOf(70))
                .referenceType("SALES_ORDER")
                .referenceId(1L)
                .reason("출고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction2, "id", 2L);

        given(inventoryTransactionRepository.findAll())
            .willReturn(List.of(transaction1, transaction2));

        // when
        var result = inventoryTransactionService.getTransactions(condition, page, context);

        // then
        assertThat(result).hasSize(2);
        assertThat(result.get(0).id()).isEqualTo(1L);
        assertThat(result.get(0).transactionType()).isEqualTo("INBOUND");
        assertThat(result.get(1).id()).isEqualTo(2L);
        assertThat(result.get(1).transactionType()).isEqualTo("OUTBOUND");
      }
    }
  }

  // ==================== getTransaction ====================

  @Nested
  @DisplayName("getTransaction 메서드는")
  class GetTransaction {

    @Nested
    @DisplayName("존재하는 거래 ID로 조회하면")
    class WithExistingId {

      /**
       * 재고 거래 단건 조회 테스트 - 정상 케이스
       *
       * <p>시나리오: 존재하는 거래 ID로 조회 시 해당 거래 정보가 정상적으로 반환되는지 확인한다.
       *
       * <p>관점: 거래 조회 기능의 기본 동작 검증. 거래 유형, 제품 ID, 수량 변화, 변경 후 수량 등 핵심 정보 반환 확인.
       *
       * <p>Given: ID가 1인 거래가 존재함 When: getTransaction(1L) 호출 Then: 해당 거래 정보 반환
       */
      @Test
      @DisplayName("거래 정보를 반환한다")
      void returnsTransactionInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);
        var transaction =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction, "id", 1L);
        var context = adminContext();

        given(inventoryTransactionRepository.findById(1L)).willReturn(Optional.of(transaction));

        // when
        var result = inventoryTransactionService.getTransaction(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.transactionType()).isEqualTo("INBOUND");
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.quantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(result.afterQuantity()).isEqualByComparingTo(BigDecimal.valueOf(100));
      }
    }

    @Nested
    @DisplayName("존재하지 않는 거래 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 재고 거래 단건 조회 테스트 - 예외 케이스 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 거래 ID로 조회 시 예외가 발생하는지 확인한다.
       *
       * <p>관점: 잘못된 ID에 대한 방어적 예외 처리 검증. 클라이언트에게 적절한 에러 응답 보장.
       *
       * <p>Given: ID가 999인 거래가 존재하지 않음 When: getTransaction(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(inventoryTransactionRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> inventoryTransactionService.getTransaction(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getTransactionsByReference ====================

  @Nested
  @DisplayName("getTransactionsByReference 메서드는")
  class GetTransactionsByReference {

    String referenceType = "PURCHASE_ORDER";
    Long referenceId = 1L;
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("해당 참조에 대한 거래가 없을 때")
    class WhenNoTransactionsForReference {

      /**
       * 참조별 재고 거래 조회 - 빈 결과
       *
       * <p>시나리오: 해당 참조에 대한 거래가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: PURCHASE_ORDER/1에 대한 거래 없음 When: getTransactionsByReference("PURCHASE_ORDER", 1L,
       * page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(
                inventoryTransactionRepository.findByReferenceTypeAndReferenceId(
                    referenceType, referenceId))
            .willReturn(List.of());

        // when
        var result =
            inventoryTransactionService.getTransactionsByReference(
                referenceType, referenceId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("해당 참조에 대한 거래가 있을 때")
    class WhenTransactionsExistForReference {

      /**
       * 참조별 재고 거래 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 해당 참조에 대한 거래가 있을 때 목록을 반환한다.
       *
       * <p>관점: 참조 유형/ID 기반 필터링 검증
       *
       * <p>Given: PURCHASE_ORDER/1에 대한 거래 2건 존재 When: getTransactionsByReference("PURCHASE_ORDER",
       * 1L, page, context) 호출 Then: 2건의 거래 목록 반환
       */
      @Test
      @DisplayName("거래 목록을 반환한다")
      void returnsTransactionList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var transaction =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction, "id", 1L);

        given(
                inventoryTransactionRepository.findByReferenceTypeAndReferenceId(
                    referenceType, referenceId))
            .willReturn(List.of(transaction));

        // when
        var result =
            inventoryTransactionService.getTransactionsByReference(
                referenceType, referenceId, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).referenceType()).isEqualTo("PURCHASE_ORDER");
        assertThat(result.get(0).referenceId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getTransactionsByProduct ====================

  @Nested
  @DisplayName("getTransactionsByProduct 메서드는")
  class GetTransactionsByProduct {

    Long productId = 1L;
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("해당 상품에 대한 거래가 없을 때")
    class WhenNoTransactionsForProduct {

      /**
       * 상품별 재고 거래 조회 - 빈 결과
       *
       * <p>시나리오: 해당 상품에 대한 거래가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 상품 ID 1에 대한 거래 없음 When: getTransactionsByProduct(1L, page, context) 호출 Then: 빈 목록
       * 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryTransactionRepository.findByProductIdOrderByTransactionAtDesc(productId))
            .willReturn(List.of());

        // when
        var result = inventoryTransactionService.getTransactionsByProduct(productId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("해당 상품에 대한 거래가 있을 때")
    class WhenTransactionsExistForProduct {

      /**
       * 상품별 재고 거래 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 해당 상품에 대한 거래가 있을 때 목록을 반환한다.
       *
       * <p>관점: 상품 ID 기반 필터링 검증
       *
       * <p>Given: 상품 ID 1에 대한 거래 2건 존재 When: getTransactionsByProduct(1L, page, context) 호출 Then:
       * 2건의 거래 목록 반환
       */
      @Test
      @DisplayName("거래 목록을 반환한다")
      void returnsTransactionList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var transaction =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction, "id", 1L);

        given(inventoryTransactionRepository.findByProductIdOrderByTransactionAtDesc(productId))
            .willReturn(List.of(transaction));

        // when
        var result = inventoryTransactionService.getTransactionsByProduct(productId, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).productId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getTransactionsByLot ====================

  @Nested
  @DisplayName("getTransactionsByLot 메서드는")
  class GetTransactionsByLot {

    Long lotId = 1L;
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("해당 LOT에 대한 거래가 없을 때")
    class WhenNoTransactionsForLot {

      /**
       * LOT별 재고 거래 조회 - 빈 결과
       *
       * <p>시나리오: 해당 LOT에 대한 거래가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: LOT ID 1에 대한 거래 없음 When: getTransactionsByLot(1L, page, context) 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryTransactionRepository.findByLotIdOrderByTransactionAtDesc(lotId))
            .willReturn(List.of());

        // when
        var result = inventoryTransactionService.getTransactionsByLot(lotId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("해당 LOT에 대한 거래가 있을 때")
    class WhenTransactionsExistForLot {

      /**
       * LOT별 재고 거래 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 해당 LOT에 대한 거래가 있을 때 목록을 반환한다.
       *
       * <p>관점: LOT ID 기반 필터링 검증
       *
       * <p>Given: LOT ID 1에 대한 거래 2건 존재 When: getTransactionsByLot(1L, page, context) 호출 Then: 2건의
       * 거래 목록 반환
       */
      @Test
      @DisplayName("거래 목록을 반환한다")
      void returnsTransactionList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var transaction =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction, "id", 1L);

        given(inventoryTransactionRepository.findByLotIdOrderByTransactionAtDesc(lotId))
            .willReturn(List.of(transaction));

        // when
        var result = inventoryTransactionService.getTransactionsByLot(lotId, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).lotId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getTransactionsByLocation ====================

  @Nested
  @DisplayName("getTransactionsByLocation 메서드는")
  class GetTransactionsByLocation {

    Long locationId = 1L;
    PageRequest page = defaultPage();
    ServiceContext context = adminContext();

    @Nested
    @DisplayName("해당 로케이션에 대한 거래가 없을 때")
    class WhenNoTransactionsForLocation {

      /**
       * 로케이션별 재고 거래 조회 - 빈 결과
       *
       * <p>시나리오: 해당 로케이션에 대한 거래가 없을 때 빈 목록을 반환한다.
       *
       * <p>관점: 빈 결과 처리 검증
       *
       * <p>Given: 로케이션 ID 1에 대한 거래 없음 When: getTransactionsByLocation(1L, page, context) 호출 Then: 빈
       * 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(inventoryTransactionRepository.findByLocationIdOrderByTransactionAtDesc(locationId))
            .willReturn(List.of());

        // when
        var result =
            inventoryTransactionService.getTransactionsByLocation(locationId, page, context);

        // then
        assertThat(result).isEmpty();
      }
    }

    @Nested
    @DisplayName("해당 로케이션에 대한 거래가 있을 때")
    class WhenTransactionsExistForLocation {

      /**
       * 로케이션별 재고 거래 조회 - 정상 (결과 있음)
       *
       * <p>시나리오: 해당 로케이션에 대한 거래가 있을 때 목록을 반환한다.
       *
       * <p>관점: 로케이션 ID 기반 필터링 검증
       *
       * <p>Given: 로케이션 ID 1에 대한 거래 2건 존재 When: getTransactionsByLocation(1L, page, context) 호출
       * Then: 2건의 거래 목록 반환
       */
      @Test
      @DisplayName("거래 목록을 반환한다")
      void returnsTransactionList() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var warehouse = warehouse();
        ReflectionTestUtils.setField(warehouse, "id", 1L);
        var location = location(warehouse);
        ReflectionTestUtils.setField(location, "id", 1L);
        var lot = lot(product);
        ReflectionTestUtils.setField(lot, "id", 1L);

        var transaction =
            InventoryTransaction.builder()
                .product(product)
                .lot(lot)
                .location(location)
                .transactionType("INBOUND")
                .quantityChange(BigDecimal.valueOf(100))
                .quantityAfter(BigDecimal.valueOf(100))
                .referenceType("PURCHASE_ORDER")
                .referenceId(1L)
                .reason("입고")
                .createdBy(1L)
                .build();
        ReflectionTestUtils.setField(transaction, "id", 1L);

        given(inventoryTransactionRepository.findByLocationIdOrderByTransactionAtDesc(locationId))
            .willReturn(List.of(transaction));

        // when
        var result =
            inventoryTransactionService.getTransactionsByLocation(locationId, page, context);

        // then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).locationId()).isEqualTo(1L);
      }
    }
  }
}
