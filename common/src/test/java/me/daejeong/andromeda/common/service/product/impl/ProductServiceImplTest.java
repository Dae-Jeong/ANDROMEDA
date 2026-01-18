package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.CategoryFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.product.Unit;
import me.daejeong.andromeda.common.dto.product.CreateProductCommand;
import me.daejeong.andromeda.common.dto.product.UpdateProductCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.repository.product.UnitRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("ProductServiceImpl")
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

  @InjectMocks private ProductServiceImpl productService;

  @Mock private ProductRepository productRepository;
  @Mock private CategoryRepository categoryRepository;
  @Mock private UnitRepository unitRepository;

  @Nested
  @DisplayName("getProduct 메서드는")
  class GetProduct {

    /** Given: 상품 ID 1에 해당하는 상품이 존재함 When: getProduct(1) 호출 Then: 상품 코드, 이름 등 상세 정보 반환 */
    @Test
    @DisplayName("존재하는 ID로 조회하면 상품 정보를 반환한다")
    void success() {
      // given
      Long productId = 1L;
      Category category = electronicsCategory();
      Unit unit = eaUnit();
      Product product = product(category, unit);
      given(productRepository.findById(productId)).willReturn(Optional.of(product));

      // when
      var result = productService.getProduct(productId);

      // then
      assertThat(result.code()).isEqualTo("PROD-001");
      assertThat(result.name()).isEqualTo("테스트 상품");
      then(productRepository).should().findById(productId);
    }

    /** Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: getProduct(999) 호출 Then: PRODUCT_001 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 ID로 조회하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      Long productId = 999L;
      given(productRepository.findById(productId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productService.getProduct(productId))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }

  @Nested
  @DisplayName("createProduct 메서드는")
  class CreateProduct {

    /** Given: 유효한 상품 생성 커맨드와 관리자 컨텍스트 When: createProduct() 호출 Then: 상품이 생성되고 상세 정보 반환 */
    @Test
    @DisplayName("유효한 정보로 상품을 생성한다")
    void success() {
      // given
      CreateProductCommand command = createProductCommand();
      ServiceContext context = adminContext();
      Category category = electronicsCategory();
      Unit unit = eaUnit();

      given(productRepository.existsByCode(command.code())).willReturn(false);
      given(categoryRepository.findById(command.categoryId())).willReturn(Optional.of(category));
      given(unitRepository.findById(command.baseUnitCode())).willReturn(Optional.of(unit));
      given(productRepository.save(any(Product.class)))
          .willAnswer(invocation -> invocation.getArgument(0));

      // when
      var result = productService.createProduct(command, context);

      // then
      assertThat(result.code()).isEqualTo(command.code());
      assertThat(result.name()).isEqualTo(command.name());
      then(productRepository).should().save(any(Product.class));
    }

    /** Given: 이미 존재하는 상품 코드로 생성 시도 When: createProduct() 호출 Then: PRODUCT_002 예외 발생 */
    @Test
    @DisplayName("중복된 코드로 생성하면 예외가 발생한다")
    void duplicateCode_throwsException() {
      // given
      CreateProductCommand command = createProductCommand();
      ServiceContext context = adminContext();
      given(productRepository.existsByCode(command.code())).willReturn(true);

      // when & then
      assertThatThrownBy(() -> productService.createProduct(command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_002);
    }

    /** Given: 존재하지 않는 카테고리 ID로 생성 시도 When: createProduct() 호출 Then: PRODUCT_005 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 카테고리 ID로 생성하면 예외가 발생한다")
    void categoryNotFound_throwsException() {
      // given
      CreateProductCommand command = createProductCommand();
      ServiceContext context = adminContext();
      given(productRepository.existsByCode(command.code())).willReturn(false);
      given(categoryRepository.findById(command.categoryId())).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productService.createProduct(command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }

    /** Given: 존재하지 않는 단위 코드로 생성 시도 When: createProduct() 호출 Then: PRODUCT_004 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 단위 코드로 생성하면 예외가 발생한다")
    void unitNotFound_throwsException() {
      // given
      CreateProductCommand command = createProductCommand();
      ServiceContext context = adminContext();
      Category category = electronicsCategory();

      given(productRepository.existsByCode(command.code())).willReturn(false);
      given(categoryRepository.findById(command.categoryId())).willReturn(Optional.of(category));
      given(unitRepository.findById(command.baseUnitCode())).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productService.createProduct(command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_004);
    }

    /**
     * Given: 카테고리와 단위 없이 최소 정보만으로 생성 시도 When: createProduct() 호출 Then: 상품이 생성되고 category,
     * baseUnitCode는 null
     */
    @Test
    @DisplayName("카테고리와 단위 없이도 상품을 생성할 수 있다")
    void withoutCategoryAndUnit_success() {
      // given
      CreateProductCommand command =
          CreateProductCommand.builder().code("SIMPLE-001").name("심플 상품").build();
      ServiceContext context = adminContext();

      given(productRepository.existsByCode(command.code())).willReturn(false);
      given(productRepository.save(any(Product.class)))
          .willAnswer(invocation -> invocation.getArgument(0));

      // when
      var result = productService.createProduct(command, context);

      // then
      assertThat(result.code()).isEqualTo("SIMPLE-001");
      assertThat(result.name()).isEqualTo("심플 상품");
      assertThat(result.category()).isNull();
      assertThat(result.baseUnitCode()).isNull();
    }
  }

  @Nested
  @DisplayName("updateProduct 메서드는")
  class UpdateProduct {

    /** Given: 상품 ID 1에 해당하는 상품이 존재함 When: updateProduct() 호출 Then: 상품 정보가 수정되고 수정된 정보 반환 */
    @Test
    @DisplayName("존재하는 상품을 수정한다")
    void success() {
      // given
      Long productId = 1L;
      UpdateProductCommand command = updateProductCommand();
      ServiceContext context = adminContext();
      Category category = electronicsCategory();
      Unit unit = eaUnit();
      Product product = product(category, unit);

      given(productRepository.findById(productId)).willReturn(Optional.of(product));
      given(categoryRepository.findById(command.categoryId())).willReturn(Optional.of(category));

      // when
      var result = productService.updateProduct(productId, command, context);

      // then
      assertThat(result.name()).isEqualTo(command.name());
      assertThat(result.description()).isEqualTo(command.description());
      assertThat(result.manufacturer()).isEqualTo(command.manufacturer());
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: updateProduct(999, ...) 호출 Then: PRODUCT_001 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품을 수정하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      Long productId = 999L;
      UpdateProductCommand command = updateProductCommand();
      ServiceContext context = adminContext();
      given(productRepository.findById(productId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productService.updateProduct(productId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }

  @Nested
  @DisplayName("deleteProduct 메서드는")
  class DeleteProduct {

    /**
     * Given: 상품 ID 1에 해당하는 활성 상품이 존재함 When: deleteProduct(1, context) 호출 Then: 상품이 비활성화됨 (active =
     * false)
     */
    @Test
    @DisplayName("존재하는 상품을 비활성화한다")
    void success() {
      // given
      Long productId = 1L;
      ServiceContext context = adminContext();
      Category category = electronicsCategory();
      Unit unit = eaUnit();
      Product product = product(category, unit);

      given(productRepository.findById(productId)).willReturn(Optional.of(product));

      // when
      productService.deleteProduct(productId, context);

      // then
      assertThat(product.getActive()).isFalse();
    }

    /**
     * Given: 상품 ID 999에 해당하는 상품이 존재하지 않음 When: deleteProduct(999, context) 호출 Then: PRODUCT_001 예외
     * 발생
     */
    @Test
    @DisplayName("존재하지 않는 상품을 삭제하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      Long productId = 999L;
      ServiceContext context = adminContext();
      given(productRepository.findById(productId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> productService.deleteProduct(productId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_001);
    }
  }
}
