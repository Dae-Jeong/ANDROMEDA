package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.BarcodeFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Barcode;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.BarcodeRepository;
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

@DisplayName("BarcodeServiceImpl")
@ExtendWith(MockitoExtension.class)
class BarcodeServiceImplTest {

  @InjectMocks private BarcodeServiceImpl barcodeService;

  @Mock private BarcodeRepository barcodeRepository;
  @Mock private ProductRepository productRepository;

  // ==================== getProductByBarcode ====================

  @Nested
  @DisplayName("getProductByBarcode 메서드는")
  class GetProductByBarcode {

    @Nested
    @DisplayName("존재하는 바코드로 조회하면")
    class WithExistingBarcode {

      /**
       * 바코드로 상품 조회 - 정상
       *
       * <p>시나리오: 존재하는 바코드로 조회 시 해당 상품 정보를 반환한다
       *
       * <p>관점: 바코드를 통해 연결된 상품 정보를 ProductInfo로 변환하여 반환하는지 검증
       *
       * <p>Given: 바코드 "8801234567890"이 존재함 When: getProductByBarcode("8801234567890") 호출 Then: 해당
       * 상품 정보 반환
       */
      @Test
      @DisplayName("상품 정보를 반환한다")
      void returnsProductInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var barcode = primaryBarcode(product);
        ReflectionTestUtils.setField(barcode, "id", 1L);

        given(barcodeRepository.findByBarcode("8801234567890")).willReturn(Optional.of(barcode));

        // when
        var result = barcodeService.getProductByBarcode("8801234567890");

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("PROD-001");
        assertThat(result.name()).isEqualTo("테스트 상품");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 바코드로 조회하면")
    class WithNonExistingBarcode {

      /**
       * 바코드로 상품 조회 - 예외 (존재하지 않는 바코드)
       *
       * <p>시나리오: 존재하지 않는 바코드로 조회 시 예외가 발생한다
       *
       * <p>관점: 바코드 조회 결과가 없을 때 적절한 예외 처리 검증
       *
       * <p>Given: 바코드 "0000000000000"이 존재하지 않음 When: getProductByBarcode("0000000000000") 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(barcodeRepository.findByBarcode("0000000000000")).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> barcodeService.getProductByBarcode("0000000000000"))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createBarcode ====================

  @Nested
  @DisplayName("createBarcode 메서드는")
  class CreateBarcode {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 바코드 생성 - 정상
       *
       * <p>시나리오: 유효한 생성 커맨드로 바코드를 생성하고 정보를 반환한다
       *
       * <p>관점: 바코드 엔티티가 올바르게 생성되고 저장되는지, 생성자 정보가 기록되는지 검증
       *
       * <p>Given: 중복되지 않는 바코드 값을 가진 생성 커맨드 When: createBarcode() 호출 Then: 바코드가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("바코드를 생성하고 정보를 반환한다")
      void createsAndReturnsBarcodeInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createBarcodeCommand();
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(barcodeRepository.existsByBarcode(command.barcode())).willReturn(false);
        given(barcodeRepository.save(any(Barcode.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Barcode.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = barcodeService.createBarcode(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.barcode()).isEqualTo(command.barcode());
        assertThat(result.barcodeType()).isEqualTo(command.barcodeType());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Barcode.class);
        then(barcodeRepository).should().save(captor.capture());
        var savedBarcode = captor.getValue();
        assertThat(savedBarcode.getBarcode()).isEqualTo(command.barcode());
        assertThat(savedBarcode.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 바코드로 호출하면")
    class WithDuplicateBarcode {

      /**
       * 바코드 생성 - 예외 (중복 바코드)
       *
       * <p>시나리오: 이미 존재하는 바코드 값으로 생성 시도 시 예외가 발생한다
       *
       * <p>관점: 바코드 값 중복 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 이미 존재하는 바코드 값 When: createBarcode() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createBarcodeCommand();
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(barcodeRepository.existsByBarcode(command.barcode())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> barcodeService.createBarcode(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품에 바코드를 생성하면")
    class WithNonExistingProduct {

      /**
       * 바코드 생성 - 예외 (존재하지 않는 상품)
       *
       * <p>시나리오: 존재하지 않는 상품에 바코드 생성 시도 시 예외가 발생한다
       *
       * <p>관점: 상품 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 존재하지 않는 상품 ID When: createBarcode() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createBarcodeCommand();
        var context = adminContext();

        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> barcodeService.createBarcode(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateBarcode ====================

  @Nested
  @DisplayName("updateBarcode 메서드는")
  class UpdateBarcode {

    @Nested
    @DisplayName("존재하는 바코드를 수정하면")
    class WithExistingBarcode {

      /**
       * 바코드 수정 - 정상
       *
       * <p>시나리오: 존재하는 바코드를 유효한 커맨드로 수정하고 정보를 반환한다
       *
       * <p>관점: 바코드 엔티티의 필드가 올바르게 수정되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 바코드가 존재함 When: updateBarcode() 호출 Then: 바코드 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 바코드 정보를 반환한다")
      void updatesAndReturnsBarcodeInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var barcode = primaryBarcode(product);
        ReflectionTestUtils.setField(barcode, "id", 1L);
        var command = updateBarcodeCommand();
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(barcodeRepository.findById(1L)).willReturn(Optional.of(barcode));

        // when
        var result = barcodeService.updateBarcode(1L, 1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.isPrimary()).isEqualTo(command.isPrimary());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 바코드를 수정하면")
    class WithNonExistingBarcode {

      /**
       * 바코드 수정 - 예외 (존재하지 않는 바코드)
       *
       * <p>시나리오: 존재하지 않는 바코드를 수정 시도 시 예외가 발생한다
       *
       * <p>관점: 수정 대상 바코드의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: ID가 999인 바코드가 존재하지 않음 When: updateBarcode() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateBarcodeCommand();
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(barcodeRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> barcodeService.updateBarcode(1L, 999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("다른 상품의 바코드를 수정하면")
    class WithDifferentProductBarcode {

      /**
       * 바코드 수정 - 예외 (다른 상품의 바코드)
       *
       * <p>시나리오: 다른 상품에 속한 바코드를 수정 시도 시 예외가 발생한다
       *
       * <p>관점: 바코드와 상품 간의 소유권 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 상품 ID 2에 속한 바코드를 상품 ID 1에서 수정 시도 When: updateBarcode() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 2L);
        var barcode = primaryBarcode(product);
        ReflectionTestUtils.setField(barcode, "id", 1L);
        var command = updateBarcodeCommand();
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(barcodeRepository.findById(1L)).willReturn(Optional.of(barcode));

        // when & then
        assertThatThrownBy(() -> barcodeService.updateBarcode(1L, 1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteBarcode ====================

  @Nested
  @DisplayName("deleteBarcode 메서드는")
  class DeleteBarcode {

    @Nested
    @DisplayName("존재하는 바코드를 삭제하면")
    class WithExistingBarcode {

      /**
       * 바코드 삭제 - 정상
       *
       * <p>시나리오: 존재하는 바코드를 삭제하면 비활성화(soft delete)된다
       *
       * <p>관점: 바코드의 active 필드가 false로 변경되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 바코드가 존재함 When: deleteBarcode() 호출 Then: 바코드가 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("바코드를 비활성화한다")
      void deactivatesBarcode() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var barcode = primaryBarcode(product);
        ReflectionTestUtils.setField(barcode, "id", 1L);
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(barcodeRepository.findById(1L)).willReturn(Optional.of(barcode));

        // when
        barcodeService.deleteBarcode(1L, 1L, context);

        // then
        assertThat(barcode.getActive()).isFalse();
        assertThat(barcode.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 바코드를 삭제하면")
    class WithNonExistingBarcode {

      /**
       * 바코드 삭제 - 예외 (존재하지 않는 바코드)
       *
       * <p>시나리오: 존재하지 않는 바코드를 삭제 시도 시 예외가 발생한다
       *
       * <p>관점: 삭제 대상 바코드의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: ID가 999인 바코드가 존재하지 않음 When: deleteBarcode() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(barcodeRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> barcodeService.deleteBarcode(1L, 999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
