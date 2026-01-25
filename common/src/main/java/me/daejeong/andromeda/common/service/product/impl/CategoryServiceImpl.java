package me.daejeong.andromeda.common.service.product.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CategorySearchCondition;
import me.daejeong.andromeda.common.dto.product.CreateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.UpdateCategoryCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.product.CategoryRepository;
import me.daejeong.andromeda.common.repository.product.ProductRepository;
import me.daejeong.andromeda.common.service.product.CategoryService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 카테고리 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;

  @Override
  public List<CategoryInfo> getCategories(CategorySearchCondition condition, PageRequest page) {
    // TODO: QueryDSL 또는 Specification 기반 동적 쿼리 구현
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public CategoryInfo getCategory(Long id) {
    var category =
        categoryRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    return toInfo(category);
  }

  @Override
  @Transactional
  public CategoryInfo createCategory(CreateCategoryCommand command, ServiceContext context) {
    // 코드 중복 검증
    if (categoryRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.COMMON_005);
    }

    // 상위 카테고리 조회 (선택적)
    Category parentCategory = null;
    if (command.parentCategoryId() != null) {
      parentCategory =
          categoryRepository
              .findById(command.parentCategoryId())
              .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    }

    var category =
        Category.builder()
            .code(command.code())
            .name(command.name())
            .parentCategory(parentCategory)
            .description(command.description())
            .createdBy(context.userId())
            .build();

    var saved = categoryRepository.save(category);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public CategoryInfo updateCategory(
      Long id, UpdateCategoryCommand command, ServiceContext context) {
    var category =
        categoryRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));

    // 상위 카테고리 조회 (선택적)
    Category parentCategory = category.getParentCategory();
    if (command.parentCategoryId() != null) {
      parentCategory =
          categoryRepository
              .findById(command.parentCategoryId())
              .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    }

    category.update(command.name(), parentCategory, command.description(), context.userId());

    return toInfo(category);
  }

  @Override
  @Transactional
  public void deleteCategory(Long id, ServiceContext context) {
    var category =
        categoryRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    category.deactivate(context.userId());
  }

  @Override
  public List<CategoryInfo> getChildCategories(Long id) {
    // 부모 카테고리 존재 확인
    if (!categoryRepository.existsById(id)) {
      throw new BusinessException(ErrorCode.PRODUCT_005);
    }
    return categoryRepository.findByParentCategoryId(id).stream().map(this::toInfo).toList();
  }

  @Override
  public List<ProductInfo> getCategoryProducts(Long id, PageRequest page) {
    // TODO: Product 연동 후 구현
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<CategoryInfo> getCategoryTree() {
    // 최상위 카테고리부터 조회
    return categoryRepository.findByParentCategoryIsNull().stream().map(this::toInfo).toList();
  }

  @Override
  @Transactional
  public CategoryInfo moveCategory(Long id, Long newParentId, ServiceContext context) {
    var category =
        categoryRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));

    Category newParent = null;
    if (newParentId != null) {
      newParent =
          categoryRepository
              .findById(newParentId)
              .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_005));
    }

    category.update(category.getName(), newParent, category.getDescription(), context.userId());
    return toInfo(category);
  }

  private CategoryInfo toInfo(Category category) {
    return CategoryInfo.builder()
        .id(category.getId())
        .code(category.getCode())
        .name(category.getName())
        .parentCategoryId(
            category.getParentCategory() != null ? category.getParentCategory().getId() : null)
        .parentCategoryName(
            category.getParentCategory() != null ? category.getParentCategory().getName() : null)
        .description(category.getDescription())
        .active(category.getActive())
        .createdAt(category.getCreatedAt())
        .createdBy(category.getCreatedBy())
        .updatedAt(category.getUpdatedAt())
        .updatedBy(category.getUpdatedBy())
        .build();
  }
}
