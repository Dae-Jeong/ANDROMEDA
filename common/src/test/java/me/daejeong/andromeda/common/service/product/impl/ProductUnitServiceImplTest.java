package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductUnitFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.product.ProductUnit;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateProductUnitCommand;
import me.daejeong.andromeda.common.dto.product.UpdateProductUnitCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.ProductUnitRepository;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

  private Product createProductWithId(Long id) {
    Product product = product();
    ReflectionTestUtils.setField(product, "id", id);
    return product;
  }

  private ProductUnit createProductUnitWithId(Long id, Product product, Unit unit) {
    ProductUnit productUnit = productUnit(product, unit);
    ReflectionTestUtils.setField(productUnit, "id", id);
    return productUnit;
  }

  @Nested
  @DisplayName("getProductUnits 메서드는")
  class GetProductUnits {

    /** Given: 상품 ID 1에 단위 2개 (EA, BOX)가 등록되어 있음 When: getProductUnits(1) 호출 Then: 단위 목록 반환 */
    @Test
    @DisplayName("상품의 단위 목록을 반환한다")
    void success() {
      // given
      Long productId = 1L;
      Product product = createProductWithId(productId);
      Unit eaUnit = eaUnit();
      Unit boxUnit = boxUnit();
      ProductUnit pu1 = createProductUnitWithId(1L, product, eaUnit);
      ProductUnit pu2 = createProductUnitWithId(2L, product, boxUnit);

      given(productRepository.existsById(productId)).willReturn(true);
      given(productUnitRepository.findByProductId(productId)).willReturn(List.of(pu1, pu2));

      // when
      var result = productUnitService.getProductUnits(productId);

      // then
      assertThat(result).hasSize(2);
      assertThat(result).extracting("unitCode").containsExactly("EA", "BOX");
    }

    /** Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: getProductUnits(999) 호출 Then: PRODUCT_001 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 상품의 단위를 조회하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(() -> productUnitService.getProductUnits(productId))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }

  @Nested
  @DisplayName("addProductUnit 메서드는")
  class AddProductUnit {

    /**
     * Given: 상품 ID 1이 존재하고 유효한 단위 추가 커맨드 When: addProductUnit(1, command, context) 호출 Then: 상품 단위가
     * 생성되고 상세 정보 반환
     */
    @Test
    @DisplayName("유효한 정보로 상품 단위를 추가한다")
    void success() {
      // given
      Long productId = 1L;
      CreateProductUnitCommand command = createProductUnitCommand();
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);
      Unit boxUnit = boxUnit();

      given(productRepository.findById(productId)).willReturn(Optional.of(product));
      given(unitRepository.findById(command.unitCode())).willReturn(Optional.of(boxUnit));
      given(productUnitRepository.existsByProductIdAndUnitCode(productId, command.unitCode()))
          .willReturn(false);
      given(productUnitRepository.save(any(ProductUnit.class)))
          .willAnswer(
              invocation -> {
                ProductUnit saved = invocation.getArgument(0);
                ReflectionTestUtils.setField(saved, "id", 1L);
                return saved;
              });

      // when
      var result = productUnitService.addProductUnit(productId, command, context);

      // then
      assertThat(result.unitCode()).isEqualTo(command.unitCode());
      assertThat(result.conversionRate()).isEqualByComparingTo(command.conversionRate());
      then(productUnitRepository).should().save(any(ProductUnit.class));
    }

    /**
     * Given: 상품 ID 1에 이미 BOX 단위가 등록되어 있음 When: 동일한 단위로 addProductUnit() 호출 Then: COMMON_005 예외 발생
     * (중복)
     */
    @Test
    @DisplayName("이미 존재하는 단위를 추가하면 예외가 발생한다")
    void duplicateUnit_throwsException() {
      // given
      Long productId = 1L;
      CreateProductUnitCommand command = createProductUnitCommand();
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);
      Unit boxUnit = boxUnit();

      given(productRepository.findById(productId)).willReturn(Optional.of(product));
      given(unitRepository.findById(command.unitCode())).willReturn(Optional.of(boxUnit));
      given(productUnitRepository.existsByProductIdAndUnitCode(productId, command.unitCode()))
          .willReturn(true);

      // when & then
      assertThatThrownBy(() -> productUnitService.addProductUnit(productId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.COMMON_005);
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: addProductUnit(999, ...) 호출 Then: PRODUCT_001 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품에 단위를 추가하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      CreateProductUnitCommand command = createProductUnitCommand();
      ServiceContext context = adminContext();

      given(productRepository.findById(productId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productUnitService.addProductUnit(productId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }

    /**
     * Given: 단위 코드 "INVALID"에 해당하는 단위가 존재하지 않음 When: addProductUnit() 호출 Then: PRODUCT_004 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 단위를 추가하면 예외가 발생한다")
    void unitNotFound_throwsException() {
      // given
      Long productId = 1L;
      CreateProductUnitCommand command = createProductUnitCommand();
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);

      given(productRepository.findById(productId)).willReturn(Optional.of(product));
      given(unitRepository.findById(command.unitCode())).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productUnitService.addProductUnit(productId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }
  }

  @Nested
  @DisplayName("updateProductUnit 메서드는")
  class UpdateProductUnit {

    /**
     * Given: 상품 ID 1에 EA 단위가 등록되어 있음 When: updateProductUnit(1, "EA", command, context) 호출 Then: 상품
     * 단위 정보가 수정되고 수정된 정보 반환
     */
    @Test
    @DisplayName("존재하는 상품 단위를 수정한다")
    void success() {
      // given
      Long productId = 1L;
      String unitCode = "EA";
      UpdateProductUnitCommand command = updateProductUnitCommand();
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);
      Unit eaUnit = eaUnit();
      ProductUnit productUnit = createProductUnitWithId(1L, product, eaUnit);

      given(productRepository.existsById(productId)).willReturn(true);
      given(productUnitRepository.findByProductIdAndUnitCode(productId, unitCode))
          .willReturn(Optional.of(productUnit));

      // when
      var result = productUnitService.updateProductUnit(productId, unitCode, command, context);

      // then
      assertThat(result.conversionRate()).isEqualByComparingTo(command.conversionRate());
      assertThat(result.isPrimary()).isEqualTo(command.isPrimary());
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: updateProductUnit(999, ...) 호출 Then: PRODUCT_001 예외
     * 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품의 단위를 수정하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      String unitCode = "EA";
      UpdateProductUnitCommand command = updateProductUnitCommand();
      ServiceContext context = adminContext();

      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(
              () -> productUnitService.updateProductUnit(productId, unitCode, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }

    /**
     * Given: 상품 ID 1에 "INVALID" 단위가 등록되어 있지 않음 When: updateProductUnit(1, "INVALID", ...) 호출 Then:
     * PRODUCT_004 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 단위를 수정하면 예외가 발생한다")
    void unitNotFound_throwsException() {
      // given
      Long productId = 1L;
      String unitCode = "INVALID";
      UpdateProductUnitCommand command = updateProductUnitCommand();
      ServiceContext context = adminContext();

      given(productRepository.existsById(productId)).willReturn(true);
      given(productUnitRepository.findByProductIdAndUnitCode(productId, unitCode))
          .willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(
              () -> productUnitService.updateProductUnit(productId, unitCode, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }
  }

  @Nested
  @DisplayName("deleteProductUnit 메서드는")
  class DeleteProductUnit {

    /**
     * Given: 상품 ID 1에 EA 단위가 등록되어 있음 When: deleteProductUnit(1, "EA", context) 호출 Then: 상품 단위가
     * 비활성화됨 (active = false)
     */
    @Test
    @DisplayName("존재하는 상품 단위를 비활성화한다")
    void success() {
      // given
      Long productId = 1L;
      String unitCode = "EA";
      ServiceContext context = adminContext();
      Product product = createProductWithId(productId);
      Unit eaUnit = eaUnit();
      ProductUnit productUnit = createProductUnitWithId(1L, product, eaUnit);

      given(productRepository.existsById(productId)).willReturn(true);
      given(productUnitRepository.findByProductIdAndUnitCode(productId, unitCode))
          .willReturn(Optional.of(productUnit));

      // when
      productUnitService.deleteProductUnit(productId, unitCode, context);

      // then
      assertThat(productUnit.getActive()).isFalse();
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: deleteProductUnit(999, "EA", context) 호출 Then:
     * PRODUCT_001 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품의 단위를 삭제하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      String unitCode = "EA";
      ServiceContext context = adminContext();

      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(() -> productUnitService.deleteProductUnit(productId, unitCode, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }

  @Nested
  @DisplayName("convertUnit 메서드는")
  class ConvertUnit {

    /**
     * Given: 상품 ID 1에 BOX (변환율 12), EA (변환율 1) 단위가 등록되어 있음 When: convertUnit(1, "BOX", "EA", 2) 호출
     * (2박스 → ?개) Then: 24개 반환 (2박스 × 12 = 24개)
     */
    @Test
    @DisplayName("단위 간 수량을 변환한다")
    void success() {
      // given
      Long productId = 1L;
      String fromUnitCode = "BOX";
      String toUnitCode = "EA";
      BigDecimal quantity = new BigDecimal("2"); // 2박스

      Product product = createProductWithId(productId);
      Unit boxUnit = boxUnit();
      Unit eaUnit = eaUnit();

      // BOX: 변환율 12 (1박스 = 12개)
      ProductUnit boxProductUnit =
          productUnit(product, boxUnit, new BigDecimal("12"), false, false);
      ReflectionTestUtils.setField(boxProductUnit, "id", 1L);

      // EA: 변환율 1 (기본 단위)
      ProductUnit eaProductUnit = productUnit(product, eaUnit, BigDecimal.ONE, true, true);
      ReflectionTestUtils.setField(eaProductUnit, "id", 2L);

      given(productRepository.existsById(productId)).willReturn(true);
      given(productUnitRepository.findByProductIdAndUnitCode(productId, fromUnitCode))
          .willReturn(Optional.of(boxProductUnit));
      given(productUnitRepository.findByProductIdAndUnitCode(productId, toUnitCode))
          .willReturn(Optional.of(eaProductUnit));

      // when
      var result = productUnitService.convertUnit(productId, fromUnitCode, toUnitCode, quantity);

      // then
      assertThat(result.fromUnitCode()).isEqualTo(fromUnitCode);
      assertThat(result.toUnitCode()).isEqualTo(toUnitCode);
      assertThat(result.fromQuantity()).isEqualByComparingTo(quantity);
      assertThat(result.toQuantity()).isEqualByComparingTo(new BigDecimal("24")); // 2박스 = 24개
      assertThat(result.conversionRate())
          .isEqualByComparingTo(new BigDecimal("12")); // BOX:EA = 12:1
    }

    /** Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: convertUnit(999, ...) 호출 Then: PRODUCT_001 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 상품의 단위를 변환하면 예외가 발생한다")
    void productNotFound_throwsException() {
      // given
      Long productId = 999L;
      given(productRepository.existsById(productId)).willReturn(false);

      // when & then
      assertThatThrownBy(
              () -> productUnitService.convertUnit(productId, "BOX", "EA", BigDecimal.ONE))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }

    /**
     * Given: 상품 ID 1에 "INVALID" 단위가 등록되어 있지 않음 When: convertUnit(1, "INVALID", "EA", 1) 호출 Then:
     * PRODUCT_004 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 원본 단위로 변환하면 예외가 발생한다")
    void fromUnitNotFound_throwsException() {
      // given
      Long productId = 1L;
      given(productRepository.existsById(productId)).willReturn(true);
      given(productUnitRepository.findByProductIdAndUnitCode(productId, "INVALID"))
          .willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(
              () -> productUnitService.convertUnit(productId, "INVALID", "EA", BigDecimal.ONE))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }
  }
}
