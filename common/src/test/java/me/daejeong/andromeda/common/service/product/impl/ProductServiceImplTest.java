package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.CategoryFixture.*;
import static me.daejeong.andromeda.common.fixture.ProductFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UnitFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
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

@DisplayName("ProductServiceImpl")
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

  @InjectMocks private ProductServiceImpl productService;

  @Mock private ProductRepository productRepository;
  @Mock private CategoryRepository categoryRepository;
  @Mock private UnitRepository unitRepository;

  // ==================== getProduct ====================

  @Nested
  @DisplayName("getProduct 메서드는")
  class GetProduct {

    @Nested
    @DisplayName("존재하는 상품 ID로 조회하면")
    class WithExistingId {

      /**
       * 상품 단건 조회 - 정상
       *
       * <p>시나리오: 존재하는 상품 ID로 조회 시 상품 정보를 반환한다
       *
       * <p>관점: Repository 조회 결과를 ProductInfo로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 상품이 존재함 When: getProduct(1L) 호출 Then: 해당 상품 정보 반환
       */
      @Test
      @DisplayName("상품 정보를 반환한다")
      void returnsProductInfo() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        given(productRepository.findById(1L)).willReturn(Optional.of(product));

        // when
        var result = productService.getProduct(1L);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("PROD-001");
        assertThat(result.name()).isEqualTo("테스트 상품");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 상품 단건 조회 - 예외 (존재하지 않는 상품)
       *
       * <p>시나리오: 존재하지 않는 상품 ID로 조회 시 예외가 발생한다
       *
       * <p>관점: 조회 결과가 없을 때 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 상품이 존재하지 않음 When: getProduct(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productService.getProduct(999L))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createProduct ====================

  @Nested
  @DisplayName("createProduct 메서드는")
  class CreateProduct {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 상품 생성 - 정상
       *
       * <p>시나리오: 유효한 생성 커맨드로 상품을 생성하고 정보를 반환한다
       *
       * <p>관점: 상품 엔티티가 올바르게 생성되고 저장되는지, 생성자 정보가 기록되는지 검증
       *
       * <p>Given: 중복되지 않는 상품 코드를 가진 생성 커맨드 When: createProduct() 호출 Then: 상품이 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("상품을 생성하고 정보를 반환한다")
      void createsAndReturnsProductInfo() {
        // given
        var command = createProductCommand();
        var context = adminContext();
        var category = electronicsCategory();
        ReflectionTestUtils.setField(category, "id", 1L);
        var unit = eaUnit();

        given(productRepository.existsByCode(command.code())).willReturn(false);
        given(categoryRepository.findById(command.categoryId())).willReturn(Optional.of(category));
        given(unitRepository.findById(command.baseUnitCode())).willReturn(Optional.of(unit));
        given(productRepository.save(any(Product.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Product.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = productService.createProduct(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Product.class);
        then(productRepository).should().save(captor.capture());
        var savedProduct = captor.getValue();
        assertThat(savedProduct.getCode()).isEqualTo(command.code());
        assertThat(savedProduct.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /**
       * 상품 생성 - 예외 (중복 코드)
       *
       * <p>시나리오: 이미 존재하는 상품 코드로 생성 시도 시 예외가 발생한다
       *
       * <p>관점: 상품 코드 중복 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 이미 존재하는 상품 코드 When: createProduct() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createProductCommand();
        var context = adminContext();

        given(productRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> productService.createProduct(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 카테고리 ID로 호출하면")
    class WithNonExistingCategory {

      /**
       * 상품 생성 - 예외 (존재하지 않는 카테고리)
       *
       * <p>시나리오: 존재하지 않는 카테고리 ID로 상품 생성 시도 시 예외가 발생한다
       *
       * <p>관점: 카테고리 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 존재하지 않는 카테고리 ID를 가진 생성 커맨드 When: createProduct() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createProductCommand();
        var context = adminContext();

        given(productRepository.existsByCode(command.code())).willReturn(false);
        given(categoryRepository.findById(command.categoryId())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productService.createProduct(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateProduct ====================

  @Nested
  @DisplayName("updateProduct 메서드는")
  class UpdateProduct {

    @Nested
    @DisplayName("존재하는 상품을 수정하면")
    class WithExistingProduct {

      /**
       * 상품 수정 - 정상
       *
       * <p>시나리오: 존재하는 상품을 유효한 커맨드로 수정하고 정보를 반환한다
       *
       * <p>관점: 상품 엔티티의 필드가 올바르게 수정되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 상품이 존재함 When: updateProduct() 호출 Then: 상품 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 상품 정보를 반환한다")
      void updatesAndReturnsProductInfo() {
        // given
        var category = electronicsCategory();
        ReflectionTestUtils.setField(category, "id", 1L);
        var unit = eaUnit();
        var product = product(category, unit);
        ReflectionTestUtils.setField(product, "id", 1L);
        var command = updateProductCommand();
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));
        given(categoryRepository.findById(command.categoryId())).willReturn(Optional.of(category));

        // when
        var result = productService.updateProduct(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품을 수정하면")
    class WithNonExistingProduct {

      /**
       * 상품 수정 - 예외 (존재하지 않는 상품)
       *
       * <p>시나리오: 존재하지 않는 상품을 수정 시도 시 예외가 발생한다
       *
       * <p>관점: 수정 대상 상품의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: ID가 999인 상품이 존재하지 않음 When: updateProduct() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateProductCommand();
        var context = adminContext();

        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productService.updateProduct(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteProduct ====================

  @Nested
  @DisplayName("deleteProduct 메서드는")
  class DeleteProduct {

    @Nested
    @DisplayName("존재하는 상품을 삭제하면")
    class WithExistingProduct {

      /**
       * 상품 삭제 - 정상
       *
       * <p>시나리오: 존재하는 상품을 삭제하면 비활성화(soft delete)된다
       *
       * <p>관점: 상품의 active 필드가 false로 변경되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 상품이 존재함 When: deleteProduct() 호출 Then: 상품이 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("상품을 비활성화한다")
      void deactivatesProduct() {
        // given
        var product = product();
        ReflectionTestUtils.setField(product, "id", 1L);
        var context = adminContext();

        given(productRepository.findById(1L)).willReturn(Optional.of(product));

        // when
        productService.deleteProduct(1L, context);

        // then
        assertThat(product.getActive()).isFalse();
        assertThat(product.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 상품을 삭제하면")
    class WithNonExistingProduct {

      /**
       * 상품 삭제 - 예외 (존재하지 않는 상품)
       *
       * <p>시나리오: 존재하지 않는 상품을 삭제 시도 시 예외가 발생한다
       *
       * <p>관점: 삭제 대상 상품의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: ID가 999인 상품이 존재하지 않음 When: deleteProduct() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(productRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> productService.deleteProduct(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
