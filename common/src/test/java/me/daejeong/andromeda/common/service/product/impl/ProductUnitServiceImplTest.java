package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductUnitFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.ProductUnit;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("ProductUnitServiceImpl")
@ExtendWith(MockitoExtension.class)
class ProductUnitServiceImplTest {

  @InjectMocks private ProductUnitServiceImpl productUnitService;

  @Mock private ProductUnitRepository productUnitRepository;
  @Mock private ProductRepository productRepository;
  @Mock private UnitRepository unitRepository;

  // ==================== addProductUnit ====================

  @Nested
  @DisplayName("addProductUnit 메서드는")
  class AddProductUnit {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 상품 단위 추가 - 정상
       *
       * <p>시나리오: 유효한 생성 커맨드로 상품 단위를 추가하고 정보를 반환한다
       *
       * <p>관점: 상품 단위 엔티티가 올바르게 생성되고 저장되는지, 생성자 정보가 기록되는지 검증
       *
       * <p>Given: 중복되지 않는 상품-단위 매핑을 가진 생성 커맨드 When: addProductUnit() 호출 Then: 상품 단위가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("상품 단위를 생성하고 정보를 반환한다")
      void createsAndReturnsProductUnitInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var unit = boxUnit();
        var command = createProductUnitCommand();
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(unitRepository.findById(command.unitCode())).willReturn(Optional.of(unit));
        given(productUnitRepository.existsByProductIdAndUnit_Code(1L, command.unitCode()))
            .willReturn(false);
        given(productUnitRepository.save(any(ProductUnit.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, ProductUnit.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = productUnitService.addProductUnit(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.unitCode()).isEqualTo(command.unitCode());
        assertThat(result.conversionRate()).isEqualTo(command.conversionRate());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(ProductUnit.class);
        then(productUnitRepository).should().save(captor.capture());
        var savedProductUnit = captor.getValue();
        assertThat(savedProductUnit.getUnit().getCode()).isEqualTo(command.unitCode());
        assertThat(savedProductUnit.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 상품-단위 매핑으로 호출하면")
    class WithDuplicateMapping {

      /**
       * 상품 단위 추가 - 예외 (중복 매핑)
       *
       * <p>시나리오: 이미 존재하는 상품-단위 매핑으로 추가 시도 시 예외가 발생한다
       *
       * <p>관점: 상품-단위 매핑 중복 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 이미 존재하는 상품-단위 매핑 When: addProductUnit() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var unit = boxUnit();
        var command = createProductUnitCommand();
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(unitRepository.findById(command.unitCode())).willReturn(Optional.of(unit));
        given(productUnitRepository.existsByProductIdAndUnit_Code(1L, command.unitCode()))
            .willReturn(true);

        // when & then
        assertThatThrownBy(() -> productUnitService.addProductUnit(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품에 단위를 추가하면")
    class WithNonExistingProduct {

      /**
       * 상품 단위 추가 - 예외 (존재하지 않는 상품)
       *
       * <p>시나리오: 존재하지 않는 상품에 단위 추가 시도 시 예외가 발생한다
       *
       * <p>관점: 상품 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 존재하지 않는 상품 ID When: addProductUnit() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createProductUnitCommand();
        var context = adminContext();

        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productUnitService.addProductUnit(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 단위로 호출하면")
    class WithNonExistingUnit {

      /**
       * 상품 단위 추가 - 예외 (존재하지 않는 단위)
       *
       * <p>시나리오: 존재하지 않는 단위 코드로 상품 단위 추가 시도 시 예외가 발생한다
       *
       * <p>관점: 단위 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 존재하지 않는 단위 코드 When: addProductUnit() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = createProductUnitCommand();
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(unitRepository.findById(command.unitCode())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productUnitService.addProductUnit(1L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateProductUnit ====================

  @Nested
  @DisplayName("updateProductUnit 메서드는")
  class UpdateProductUnit {

    @Nested
    @DisplayName("존재하는 상품 단위를 수정하면")
    class WithExistingProductUnit {

      /**
       * 상품 단위 수정 - 정상
       *
       * <p>시나리오: 존재하는 상품 단위를 유효한 커맨드로 수정하고 정보를 반환한다
       *
       * <p>관점: 상품 단위 엔티티의 필드가 올바르게 수정되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: 상품 ID 1, 단위 코드 "BOX"인 상품 단위가 존재함 When: updateProductUnit() 호출 Then: 상품 단위 정보가
       * 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 상품 단위 정보를 반환한다")
      void updatesAndReturnsProductUnitInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var unit = boxUnit();
        var productUnit = productUnit(product, unit, new BigDecimal("12"), false, false);
        ReflectionTestUtils.setField(productUnit, "id", 1L);
        var command = updateProductUnitCommand();
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "BOX"))
            .willReturn(Optional.of(productUnit));

        // when
        var result = productUnitService.updateProductUnit(1L, "BOX", command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.conversionRate()).isEqualTo(command.conversionRate());
        assertThat(result.isPrimary()).isEqualTo(command.isPrimary());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품 단위를 수정하면")
    class WithNonExistingProductUnit {

      /**
       * 상품 단위 수정 - 예외 (존재하지 않는 상품 단위)
       *
       * <p>시나리오: 존재하지 않는 상품-단위 매핑을 수정 시도 시 예외가 발생한다
       *
       * <p>관점: 수정 대상 상품 단위의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 존재하지 않는 상품-단위 매핑 When: updateProductUnit() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateProductUnitCommand();
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "INVALID"))
            .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> productUnitService.updateProductUnit(1L, "INVALID", command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteProductUnit ====================

  @Nested
  @DisplayName("deleteProductUnit 메서드는")
  class DeleteProductUnit {

    @Nested
    @DisplayName("존재하는 상품 단위를 삭제하면")
    class WithExistingProductUnit {

      /**
       * 상품 단위 삭제 - 정상
       *
       * <p>시나리오: 존재하는 상품 단위를 삭제하면 비활성화(soft delete)된다
       *
       * <p>관점: 상품 단위의 active 필드가 false로 변경되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: 상품 ID 1, 단위 코드 "BOX"인 상품 단위가 존재함 When: deleteProductUnit() 호출 Then: 상품 단위가 비활성화됨
       * (soft delete)
       */
      @Test
      @DisplayName("상품 단위를 비활성화한다")
      void deactivatesProductUnit() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var unit = boxUnit();
        var productUnit = productUnit(product, unit, new BigDecimal("12"), false, false);
        ReflectionTestUtils.setField(productUnit, "id", 1L);
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "BOX"))
            .willReturn(Optional.of(productUnit));

        // when
        productUnitService.deleteProductUnit(1L, "BOX", context);

        // then
        assertThat(productUnit.getActive()).isFalse();
        assertThat(productUnit.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품 단위를 삭제하면")
    class WithNonExistingProductUnit {

      /**
       * 상품 단위 삭제 - 예외 (존재하지 않는 상품 단위)
       *
       * <p>시나리오: 존재하지 않는 상품-단위 매핑을 삭제 시도 시 예외가 발생한다
       *
       * <p>관점: 삭제 대상 상품 단위의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 존재하지 않는 상품-단위 매핑 When: deleteProductUnit() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(productRepository.existsById(1L)).willReturn(true);
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "INVALID"))
            .willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productUnitService.deleteProductUnit(1L, "INVALID", context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== convertUnit ====================

  @Nested
  @DisplayName("convertUnit 메서드는")
  class ConvertUnit {

    @Nested
    @DisplayName("유효한 단위 변환 요청으로 호출하면")
    class WithValidConversionRequest {

      /**
       * 단위 변환 - 정상
       *
       * <p>시나리오: BOX에서 EA로 단위를 변환하면 변환율을 적용한 수량을 반환한다
       *
       * <p>관점: 단위 간 변환율 계산이 올바르게 동작하고 변환 정보가 정확히 반환되는지 검증
       *
       * <p>Given: BOX(12EA) -> EA 변환 요청 When: convertUnit(1L, "BOX", "EA", 2) 호출 Then: 24EA 반환
       */
      @Test
      @DisplayName("변환된 수량 정보를 반환한다")
      void returnsConversionInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var boxUnit = boxUnit();
        var eaUnit = eaUnit();
        var boxProductUnit = productUnit(product, boxUnit, new BigDecimal("12"), false, false);
        var eaProductUnit = productUnit(product, eaUnit, BigDecimal.ONE, true, true);

        given(productRepository.existsById(1L)).willReturn(true);
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "BOX"))
            .willReturn(Optional.of(boxProductUnit));
        given(productUnitRepository.findByProductIdAndUnit_Code(1L, "EA"))
            .willReturn(Optional.of(eaProductUnit));

        // when
        var result = productUnitService.convertUnit(1L, "BOX", "EA", new BigDecimal("2"));

        // then
        assertThat(result.productId()).isEqualTo(1L);
        assertThat(result.fromUnitCode()).isEqualTo("BOX");
        assertThat(result.toUnitCode()).isEqualTo("EA");
        assertThat(result.fromQuantity()).isEqualByComparingTo(new BigDecimal("2"));
        assertThat(result.toQuantity()).isEqualByComparingTo(new BigDecimal("24"));
        assertThat(result.conversionRate()).isEqualByComparingTo(new BigDecimal("12"));
      }
    }
  }
}
