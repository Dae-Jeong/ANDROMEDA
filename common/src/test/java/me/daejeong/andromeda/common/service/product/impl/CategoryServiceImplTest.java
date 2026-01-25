package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.CategoryFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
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

@DisplayName("CategoryServiceImpl")
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

  @InjectMocks private CategoryServiceImpl categoryService;

  @Mock private CategoryRepository categoryRepository;
  @Mock private ProductRepository productRepository;

  // ==================== getCategory ====================

  @Nested
  @DisplayName("getCategory 메서드는")
  class GetCategory {

    @Nested
    @DisplayName("존재하는 카테고리 ID로 조회하면")
    class WithExistingId {

      /**
       * 카테고리 단건 조회 - 정상
       *
       * <p>시나리오: 존재하는 카테고리 ID로 조회 시 카테고리 정보를 반환한다
       *
       * <p>관점: Repository 조회 결과를 CategoryInfo로 변환하여 반환하는지 검증
       *
       * <p>Given: ID가 1인 카테고리가 존재함 When: getCategory(1L) 호출 Then: 해당 카테고리 정보 반환
       */
      @Test
      @DisplayName("카테고리 정보를 반환한다")
      void returnsCategoryInfo() {
        // given
        var category = electronicsCategory();
        ReflectionTestUtils.setField(category, "id", 1L);
        given(categoryRepository.findById(1L)).willReturn(Optional.of(category));

        // when
        var result = categoryService.getCategory(1L);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("ELEC");
        assertThat(result.name()).isEqualTo("전자제품");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 카테고리 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 카테고리 단건 조회 - 예외 (존재하지 않는 카테고리)
       *
       * <p>시나리오: 존재하지 않는 카테고리 ID로 조회 시 예외가 발생한다
       *
       * <p>관점: 조회 결과가 없을 때 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 카테고리가 존재하지 않음 When: getCategory(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(categoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> categoryService.getCategory(999L))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createCategory ====================

  @Nested
  @DisplayName("createCategory 메서드는")
  class CreateCategory {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 카테고리 생성 - 정상
       *
       * <p>시나리오: 유효한 생성 커맨드로 카테고리를 생성하고 정보를 반환한다
       *
       * <p>관점: 카테고리 엔티티가 올바르게 생성되고 저장되는지, 생성자 정보가 기록되는지 검증
       *
       * <p>Given: 중복되지 않는 카테고리 코드를 가진 생성 커맨드 When: createCategory() 호출 Then: 카테고리가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("카테고리를 생성하고 정보를 반환한다")
      void createsAndReturnsCategoryInfo() {
        // given
        var command = createCategoryCommand();
        var context = adminContext();

        given(categoryRepository.existsByCode(command.code())).willReturn(false);
        given(categoryRepository.save(any(Category.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Category.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = categoryService.createCategory(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Category.class);
        then(categoryRepository).should().save(captor.capture());
        var savedCategory = captor.getValue();
        assertThat(savedCategory.getCode()).isEqualTo(command.code());
        assertThat(savedCategory.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("상위 카테고리를 지정하여 호출하면")
    class WithParentCategory {

      /**
       * 카테고리 생성 - 정상 (하위 카테고리)
       *
       * <p>시나리오: 상위 카테고리를 지정하여 하위 카테고리를 생성한다
       *
       * <p>관점: 계층 구조 설정이 올바르게 동작하고 상위 카테고리 정보가 반환되는지 검증
       *
       * <p>Given: 존재하는 상위 카테고리 ID를 가진 생성 커맨드 When: createCategory() 호출 Then: 상위 카테고리가 설정된 카테고리가 생성됨
       */
      @Test
      @DisplayName("상위 카테고리가 설정된 카테고리를 생성한다")
      void createsChildCategory() {
        // given
        var parentCategory = electronicsCategory();
        ReflectionTestUtils.setField(parentCategory, "id", 1L);
        var command = createChildCategoryCommand(1L);
        var context = adminContext();

        given(categoryRepository.existsByCode(command.code())).willReturn(false);
        given(categoryRepository.findById(1L)).willReturn(Optional.of(parentCategory));
        given(categoryRepository.save(any(Category.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Category.class);
                  ReflectionTestUtils.setField(saved, "id", 2L);
                  return saved;
                });

        // when
        var result = categoryService.createCategory(command, context);

        // then
        assertThat(result.id()).isEqualTo(2L);
        assertThat(result.parentCategoryId()).isEqualTo(1L);
        assertThat(result.parentCategoryName()).isEqualTo("전자제품");
      }
    }

    @Nested
    @DisplayName("이미 존재하는 코드로 호출하면")
    class WithDuplicateCode {

      /**
       * 카테고리 생성 - 예외 (중복 코드)
       *
       * <p>시나리오: 이미 존재하는 카테고리 코드로 생성 시도 시 예외가 발생한다
       *
       * <p>관점: 카테고리 코드 중복 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: 이미 존재하는 카테고리 코드 When: createCategory() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createCategoryCommand();
        var context = adminContext();

        given(categoryRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> categoryService.createCategory(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateCategory ====================

  @Nested
  @DisplayName("updateCategory 메서드는")
  class UpdateCategory {

    @Nested
    @DisplayName("존재하는 카테고리를 수정하면")
    class WithExistingCategory {

      /**
       * 카테고리 수정 - 정상
       *
       * <p>시나리오: 존재하는 카테고리를 유효한 커맨드로 수정하고 정보를 반환한다
       *
       * <p>관점: 카테고리 엔티티의 필드가 올바르게 수정되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 카테고리가 존재함 When: updateCategory() 호출 Then: 카테고리 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 카테고리 정보를 반환한다")
      void updatesAndReturnsCategoryInfo() {
        // given
        var category = electronicsCategory();
        ReflectionTestUtils.setField(category, "id", 1L);
        var command = updateCategoryCommand();
        var context = adminContext();

        given(categoryRepository.findById(1L)).willReturn(Optional.of(category));

        // when
        var result = categoryService.updateCategory(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 카테고리를 수정하면")
    class WithNonExistingCategory {

      /**
       * 카테고리 수정 - 예외 (존재하지 않는 카테고리)
       *
       * <p>시나리오: 존재하지 않는 카테고리를 수정 시도 시 예외가 발생한다
       *
       * <p>관점: 수정 대상 카테고리의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: ID가 999인 카테고리가 존재하지 않음 When: updateCategory() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateCategoryCommand();
        var context = adminContext();

        given(categoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> categoryService.updateCategory(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteCategory ====================

  @Nested
  @DisplayName("deleteCategory 메서드는")
  class DeleteCategory {

    @Nested
    @DisplayName("존재하는 카테고리를 삭제하면")
    class WithExistingCategory {

      /**
       * 카테고리 삭제 - 정상
       *
       * <p>시나리오: 존재하는 카테고리를 삭제하면 비활성화(soft delete)된다
       *
       * <p>관점: 카테고리의 active 필드가 false로 변경되고 수정자 정보가 기록되는지 검증
       *
       * <p>Given: ID가 1인 카테고리가 존재함 When: deleteCategory() 호출 Then: 카테고리가 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("카테고리를 비활성화한다")
      void deactivatesCategory() {
        // given
        var category = electronicsCategory();
        ReflectionTestUtils.setField(category, "id", 1L);
        var context = adminContext();

        given(categoryRepository.findById(1L)).willReturn(Optional.of(category));

        // when
        categoryService.deleteCategory(1L, context);

        // then
        assertThat(category.getActive()).isFalse();
        assertThat(category.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 카테고리를 삭제하면")
    class WithNonExistingCategory {

      /**
       * 카테고리 삭제 - 예외 (존재하지 않는 카테고리)
       *
       * <p>시나리오: 존재하지 않는 카테고리를 삭제 시도 시 예외가 발생한다
       *
       * <p>관점: 삭제 대상 카테고리의 존재 여부 검증 로직이 올바르게 동작하는지 검증
       *
       * <p>Given: ID가 999인 카테고리가 존재하지 않음 When: deleteCategory() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(categoryRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> categoryService.deleteCategory(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
