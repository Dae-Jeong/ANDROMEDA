package me.daejeong.andromeda.common.service.inventory.impl;

import static me.daejeong.andromeda.common.fixture.LotFixture.*;
import static me.daejeong.andromeda.common.fixture.PageRequestFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.inventory.InventoryRepository;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.repository.inventory.LotRepository;
import me.daejeong.andromeda.common.repository.partner.SupplierRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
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

    /**
     * Given: 검색 조건, 페이지 요청, 컨텍스트가 주어짐 When: getLots() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var condition = emptyCondition();
      var page = defaultPage();
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLots(condition, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getLot ====================

  @Nested
  @DisplayName("getLot 메서드는")
  class GetLot {

    @Nested
    @DisplayName("존재하는 LOT ID로 조회하면")
    class WithExistingId {

      /** Given: ID가 1인 LOT가 존재함 When: getLot(1L) 호출 Then: 해당 LOT 정보 반환 */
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

      /** Given: ID가 999인 LOT가 존재하지 않음 When: getLot(999L) 호출 Then: BusinessException 발생 */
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

      /** Given: 존재하는 제품과 중복되지 않는 LOT 번호를 가진 생성 커맨드 When: createLot() 호출 Then: LOT가 생성되고 정보가 반환됨 */
      @Test
      @DisplayName("LOT를 생성하고 정보를 반환한다")
      void createsAndReturnsLotInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createLotCommand(1L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(product));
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

      /** Given: 존재하지 않는 제품 ID 999 When: createLot() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createLotCommand(999L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> lotService.createLot(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이미 존재하는 LOT 번호로 호출하면")
    class WithDuplicateLotNumber {

      /** Given: 이미 존재하는 LOT 번호 When: createLot() 호출 Then: BusinessException 발생 */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createLotCommand(1L);
        var context = adminContext();

        given(productRepository.findByIdAndDeletedAtIsNull(1L)).willReturn(Optional.of(product));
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

      /** Given: ID가 1인 LOT가 존재함 When: updateLot() 호출 Then: LOT 정보가 수정되고 반환됨 */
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

      /** Given: ID가 999인 LOT가 존재하지 않음 When: updateLot() 호출 Then: BusinessException 발생 */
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

      /** Given: ID가 1인 LOT가 존재하고 재고가 없음 When: deleteLot() 호출 Then: LOT가 비활성화됨 (soft delete) */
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

      /** Given: ID가 999인 LOT가 존재하지 않음 When: deleteLot() 호출 Then: BusinessException 발생 */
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

      /** Given: ID가 1인 LOT에 재고가 존재함 When: deleteLot() 호출 Then: BusinessException 발생 */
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

    /**
     * Given: LOT ID와 컨텍스트가 주어짐 When: getLotInventory() 호출 Then: UnsupportedOperationException 발생
     * (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLotInventory(lotId, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getLotTransactions ====================

  @Nested
  @DisplayName("getLotTransactions 메서드는")
  class GetLotTransactions {

    /**
     * Given: LOT ID, 페이지 요청, 컨텍스트가 주어짐 When: getLotTransactions() 호출 Then:
     * UnsupportedOperationException 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      Long lotId = 1L;
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getLotTransactions(lotId, page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== getExpiringSoonLots ====================

  @Nested
  @DisplayName("getExpiringSoonLots 메서드는")
  class GetExpiringSoonLots {

    /**
     * Given: 페이지 요청과 컨텍스트가 주어짐 When: getExpiringSoonLots() 호출 Then: UnsupportedOperationException
     * 발생 (미구현)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      PageRequest page = defaultPage();
      ServiceContext context = adminContext();

      // when & then
      assertThatThrownBy(() -> lotService.getExpiringSoonLots(page, context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
