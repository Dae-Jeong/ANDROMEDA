package me.daejeong.andromeda.common.service.product.impl;

import static me.daejeong.andromeda.common.fixture.CategoryFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.dto.product.CreateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.UpdateCategoryCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("CategoryServiceImpl")
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

  @InjectMocks private CategoryServiceImpl categoryService;

  @Mock private CategoryRepository categoryRepository;
  @Mock private ProductRepository productRepository;

  @Nested
  @DisplayName("getCategory 메서드는")
  class GetCategory {

    /** Given: 카테고리 ID 1에 해당하는 카테고리가 존재함 When: getCategory(1) 호출 Then: 카테고리 코드, 이름 등 상세 정보 반환 */
    @Test
    @DisplayName("존재하는 ID로 조회하면 카테고리 정보를 반환한다")
    void success() {
      // given
      Long categoryId = 1L;
      Category category = electronicsCategory();
      given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

      // when
      var result = categoryService.getCategory(categoryId);

      // then
      assertThat(result.code()).isEqualTo("ELEC");
      assertThat(result.name()).isEqualTo("전자제품");
      then(categoryRepository).should().findById(categoryId);
    }

    /** Given: 카테고리 ID 999에 해당하는 카테고리가 존재하지 않음 When: getCategory(999) 호출 Then: PRODUCT_005 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 ID로 조회하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      Long categoryId = 999L;
      given(categoryRepository.findById(categoryId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> categoryService.getCategory(categoryId))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }
  }

  @Nested
  @DisplayName("createCategory 메서드는")
  class CreateCategory {

    /** Given: 유효한 카테고리 생성 커맨드와 관리자 컨텍스트 When: createCategory() 호출 Then: 카테고리가 생성되고 상세 정보 반환 */
    @Test
    @DisplayName("유효한 정보로 카테고리를 생성한다")
    void success() {
      // given
      CreateCategoryCommand command = createCategoryCommand();
      ServiceContext context = adminContext();

      given(categoryRepository.existsByCode(command.code())).willReturn(false);
      given(categoryRepository.save(any(Category.class)))
          .willAnswer(invocation -> invocation.getArgument(0));

      // when
      var result = categoryService.createCategory(command, context);

      // then
      assertThat(result.code()).isEqualTo(command.code());
      assertThat(result.name()).isEqualTo(command.name());
      then(categoryRepository).should().save(any(Category.class));
    }

    /** Given: 이미 존재하는 카테고리 코드로 생성 시도 When: createCategory() 호출 Then: COMMON_005 예외 발생 (중복) */
    @Test
    @DisplayName("중복된 코드로 생성하면 예외가 발생한다")
    void duplicateCode_throwsException() {
      // given
      CreateCategoryCommand command = createCategoryCommand();
      ServiceContext context = adminContext();
      given(categoryRepository.existsByCode(command.code())).willReturn(true);

      // when & then
      assertThatThrownBy(() -> categoryService.createCategory(command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.COMMON_005);
    }

    /**
     * Given: 상위 카테고리 ID가 지정된 하위 카테고리 생성 시도 When: createCategory() 호출 Then: 상위 카테고리와 연결된 하위 카테고리 생성
     */
    @Test
    @DisplayName("상위 카테고리와 함께 하위 카테고리를 생성한다")
    void withParentCategory_success() {
      // given
      Long parentId = 1L;
      CreateCategoryCommand command = createChildCategoryCommand(parentId);
      ServiceContext context = adminContext();
      Category parentCategory = electronicsCategory();

      given(categoryRepository.existsByCode(command.code())).willReturn(false);
      given(categoryRepository.findById(parentId)).willReturn(Optional.of(parentCategory));
      given(categoryRepository.save(any(Category.class)))
          .willAnswer(invocation -> invocation.getArgument(0));

      // when
      var result = categoryService.createCategory(command, context);

      // then
      assertThat(result.code()).isEqualTo(command.code());
      assertThat(result.name()).isEqualTo(command.name());
    }

    /** Given: 존재하지 않는 상위 카테고리 ID로 생성 시도 When: createCategory() 호출 Then: PRODUCT_005 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 상위 카테고리로 생성하면 예외가 발생한다")
    void parentNotFound_throwsException() {
      // given
      Long parentId = 999L;
      CreateCategoryCommand command = createChildCategoryCommand(parentId);
      ServiceContext context = adminContext();

      given(categoryRepository.existsByCode(command.code())).willReturn(false);
      given(categoryRepository.findById(parentId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> categoryService.createCategory(command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }
  }

  @Nested
  @DisplayName("updateCategory 메서드는")
  class UpdateCategory {

    /** Given: 카테고리 ID 1에 해당하는 카테고리가 존재함 When: updateCategory() 호출 Then: 카테고리 정보가 수정되고 수정된 정보 반환 */
    @Test
    @DisplayName("존재하는 카테고리를 수정한다")
    void success() {
      // given
      Long categoryId = 1L;
      UpdateCategoryCommand command = updateCategoryCommand();
      ServiceContext context = adminContext();
      Category category = electronicsCategory();

      given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

      // when
      var result = categoryService.updateCategory(categoryId, command, context);

      // then
      assertThat(result.name()).isEqualTo(command.name());
      assertThat(result.description()).isEqualTo(command.description());
    }

    /**
     * Given: 카테고리 ID 999에 해당하는 카테고리가 존재하지 않음 When: updateCategory(999, ...) 호출 Then: PRODUCT_005 예외
     * 발생
     */
    @Test
    @DisplayName("존재하지 않는 카테고리를 수정하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      Long categoryId = 999L;
      UpdateCategoryCommand command = updateCategoryCommand();
      ServiceContext context = adminContext();
      given(categoryRepository.findById(categoryId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> categoryService.updateCategory(categoryId, command, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }
  }

  @Nested
  @DisplayName("deleteCategory 메서드는")
  class DeleteCategory {

    /**
     * Given: 카테고리 ID 1에 해당하는 활성 카테고리가 존재함 When: deleteCategory(1, context) 호출 Then: 카테고리가 비활성화됨
     * (active = false)
     */
    @Test
    @DisplayName("존재하는 카테고리를 비활성화한다")
    void success() {
      // given
      Long categoryId = 1L;
      ServiceContext context = adminContext();
      Category category = electronicsCategory();

      given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

      // when
      categoryService.deleteCategory(categoryId, context);

      // then
      assertThat(category.getActive()).isFalse();
    }

    /**
     * Given: 카테고리 ID 999에 해당하는 카테고리가 존재하지 않음 When: deleteCategory(999, context) 호출 Then:
     * PRODUCT_005 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 카테고리를 삭제하면 예외가 발생한다")
    void notFound_throwsException() {
      // given
      Long categoryId = 999L;
      ServiceContext context = adminContext();
      given(categoryRepository.findById(categoryId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> categoryService.deleteCategory(categoryId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }
  }

  @Nested
  @DisplayName("getChildCategories 메서드는")
  class GetChildCategories {

    /**
     * Given: 부모 카테고리 ID 1에 하위 카테고리 2개가 존재함 When: getChildCategories(1) 호출 Then: 하위 카테고리 목록 (스마트폰,
     * 노트북) 반환
     */
    @Test
    @DisplayName("하위 카테고리 목록을 반환한다")
    void success() {
      // given
      Long parentId = 1L;
      Category parent = electronicsCategory();
      Category child1 = category("PHONE", "스마트폰", parent);
      Category child2 = category("LAPTOP", "노트북", parent);

      given(categoryRepository.existsById(parentId)).willReturn(true);
      given(categoryRepository.findByParentId(parentId)).willReturn(List.of(child1, child2));

      // when
      var result = categoryService.getChildCategories(parentId);

      // then
      assertThat(result).hasSize(2);
      assertThat(result).extracting("code").containsExactly("PHONE", "LAPTOP");
    }

    /** Given: 부모 카테고리 ID 999가 존재하지 않음 When: getChildCategories(999) 호출 Then: PRODUCT_005 예외 발생 */
    @Test
    @DisplayName("존재하지 않는 부모 카테고리 ID로 조회하면 예외가 발생한다")
    void parentNotFound_throwsException() {
      // given
      Long parentId = 999L;
      given(categoryRepository.existsById(parentId)).willReturn(false);

      // when & then
      assertThatThrownBy(() -> categoryService.getChildCategories(parentId))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }
  }

  @Nested
  @DisplayName("getCategoryTree 메서드는")
  class GetCategoryTree {

    /** Given: 최상위 카테고리 2개 (전자제품, 식품)가 존재함 When: getCategoryTree() 호출 Then: 최상위 카테고리 목록 반환 */
    @Test
    @DisplayName("최상위 카테고리 목록을 반환한다")
    void success() {
      // given
      Category elec = electronicsCategory();
      Category food = foodCategory();
      given(categoryRepository.findByParentIsNull()).willReturn(List.of(elec, food));

      // when
      var result = categoryService.getCategoryTree();

      // then
      assertThat(result).hasSize(2);
      assertThat(result).extracting("code").containsExactly("ELEC", "FOOD");
    }
  }

  @Nested
  @DisplayName("moveCategory 메서드는")
  class MoveCategory {

    /**
     * Given: 카테고리 ID 2 (스마트폰)와 새 부모 ID 1 (전자제품)이 존재함 When: moveCategory(2, 1, context) 호출 Then:
     * 스마트폰 카테고리가 전자제품 하위로 이동
     */
    @Test
    @DisplayName("카테고리를 새로운 상위 카테고리로 이동한다")
    void success() {
      // given
      Long categoryId = 2L;
      Long newParentId = 1L;
      ServiceContext context = adminContext();
      Category category = category("PHONE", "스마트폰", null);
      Category newParent = electronicsCategory();

      given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));
      given(categoryRepository.findById(newParentId)).willReturn(Optional.of(newParent));

      // when
      var result = categoryService.moveCategory(categoryId, newParentId, context);

      // then
      assertThat(result.code()).isEqualTo("PHONE");
    }

    /**
     * Given: 하위 카테고리 (스마트폰)가 전자제품 하위에 존재함 When: moveCategory(2, null, context) 호출 Then: 스마트폰 카테고리가
     * 최상위로 이동 (부모 = null)
     */
    @Test
    @DisplayName("최상위로 이동시 상위 카테고리를 null로 설정한다")
    void moveToRoot_success() {
      // given
      Long categoryId = 2L;
      ServiceContext context = adminContext();
      Category parent = electronicsCategory();
      Category category = childCategory(parent);

      given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

      // when
      var result = categoryService.moveCategory(categoryId, null, context);

      // then
      assertThat(result.code()).isEqualTo("PHONE");
    }

    /**
     * Given: 카테고리 ID 999가 존재하지 않음 When: moveCategory(999, 1, context) 호출 Then: PRODUCT_005 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 카테고리를 이동하면 예외가 발생한다")
    void categoryNotFound_throwsException() {
      // given
      Long categoryId = 999L;
      Long newParentId = 1L;
      ServiceContext context = adminContext();
      given(categoryRepository.findById(categoryId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> categoryService.moveCategory(categoryId, newParentId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }

    /**
     * Given: 카테고리 ID 2는 존재하나 새 부모 ID 999가 존재하지 않음 When: moveCategory(2, 999, context) 호출 Then:
     * PRODUCT_005 예외 발생
     */
    @Test
    @DisplayName("존재하지 않는 상위 카테고리로 이동하면 예외가 발생한다")
    void newParentNotFound_throwsException() {
      // given
      Long categoryId = 2L;
      Long newParentId = 999L;
      ServiceContext context = adminContext();
      Category category = electronicsCategory();

      given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));
      given(categoryRepository.findById(newParentId)).willReturn(Optional.empty());

      // when & then
      assertThatThrownBy(() -> categoryService.moveCategory(categoryId, newParentId, context))
          .isInstanceOf(BusinessException.class)
          .extracting("errorCode")
          .isEqualTo(ErrorCode.PRODUCT_005);
    }
  }
}
