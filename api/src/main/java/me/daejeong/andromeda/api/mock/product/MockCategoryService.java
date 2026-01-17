package me.daejeong.andromeda.api.mock.product;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CategorySearchCondition;
import me.daejeong.andromeda.common.dto.product.CreateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.ProductInfo;
import me.daejeong.andromeda.common.dto.product.UpdateCategoryCommand;
import me.daejeong.andromeda.common.service.product.CategoryService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockCategoryService implements CategoryService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, CategoryInfo> categories = new ConcurrentHashMap<>();

  public MockCategoryService() {
    initMockData();
  }

  private void initMockData() {
    categories.put(
        1L,
        CategoryInfo.builder()
            .id(1L)
            .code("ELEC")
            .name("전자제품")
            .description("전자제품 카테고리")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    categories.put(
        2L,
        CategoryInfo.builder()
            .id(2L)
            .code("FOOD")
            .name("식품")
            .description("식품 카테고리")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(90))
            .createdBy(1L)
            .build());
    categories.put(
        3L,
        CategoryInfo.builder()
            .id(3L)
            .code("CMP")
            .name("컴퓨터")
            .parentCategoryId(1L)
            .parentCategoryName("전자제품")
            .description("컴퓨터 카테고리")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(80))
            .createdBy(1L)
            .build());
    categories.put(
        4L,
        CategoryInfo.builder()
            .id(4L)
            .code("PRF")
            .name("주변기기")
            .parentCategoryId(1L)
            .parentCategoryName("전자제품")
            .description("주변기기 카테고리")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(70))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<CategoryInfo> getCategories(CategorySearchCondition condition, PageRequest page) {
    return new ArrayList<>(categories.values());
  }

  @Override
  public CategoryInfo getCategory(Long id) {
    return categories.get(id);
  }

  @Override
  public CategoryInfo createCategory(CreateCategoryCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    CategoryInfo parent =
        command.parentCategoryId() != null ? categories.get(command.parentCategoryId()) : null;

    CategoryInfo category =
        CategoryInfo.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .parentCategoryId(command.parentCategoryId())
            .parentCategoryName(parent != null ? parent.name() : null)
            .description(command.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();

    categories.put(id, category);
    return category;
  }

  @Override
  public CategoryInfo updateCategory(
      Long id, UpdateCategoryCommand command, ServiceContext context) {
    CategoryInfo existing = categories.get(id);
    if (existing == null) return null;

    CategoryInfo parent =
        command.parentCategoryId() != null
            ? categories.get(command.parentCategoryId())
            : (existing.parentCategoryId() != null
                ? categories.get(existing.parentCategoryId())
                : null);

    CategoryInfo updated =
        CategoryInfo.builder()
            .id(id)
            .code(existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .parentCategoryId(
                command.parentCategoryId() != null
                    ? command.parentCategoryId()
                    : existing.parentCategoryId())
            .parentCategoryName(parent != null ? parent.name() : null)
            .description(
                command.description() != null ? command.description() : existing.description())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    categories.put(id, updated);
    return updated;
  }

  @Override
  public void deleteCategory(Long id, ServiceContext context) {
    categories.remove(id);
  }

  @Override
  public List<CategoryInfo> getChildCategories(Long id) {
    return categories.values().stream()
        .filter(c -> id.equals(c.parentCategoryId()))
        .collect(Collectors.toList());
  }

  @Override
  public List<ProductInfo> getCategoryProducts(Long id, PageRequest page) {
    return List.of();
  }

  @Override
  public List<CategoryInfo> getCategoryTree() {
    // 최상위 카테고리만 조회 후 children 구성
    return categories.values().stream()
        .filter(c -> c.parentCategoryId() == null)
        .map(this::buildTreeNode)
        .collect(Collectors.toList());
  }

  @Override
  public CategoryInfo moveCategory(Long id, Long newParentId, ServiceContext context) {
    CategoryInfo existing = categories.get(id);
    if (existing == null) return null;

    CategoryInfo newParent = newParentId != null ? categories.get(newParentId) : null;

    CategoryInfo updated =
        CategoryInfo.builder()
            .id(id)
            .code(existing.code())
            .name(existing.name())
            .parentCategoryId(newParentId)
            .parentCategoryName(newParent != null ? newParent.name() : null)
            .description(existing.description())
            .active(existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    categories.put(id, updated);
    return updated;
  }

  private CategoryInfo buildTreeNode(CategoryInfo category) {
    List<CategoryInfo> children =
        categories.values().stream()
            .filter(c -> category.id().equals(c.parentCategoryId()))
            .map(this::buildTreeNode)
            .collect(Collectors.toList());

    return CategoryInfo.builder()
        .id(category.id())
        .code(category.code())
        .name(category.name())
        .parentCategoryId(category.parentCategoryId())
        .parentCategoryName(category.parentCategoryName())
        .description(category.description())
        .active(category.active())
        .children(children.isEmpty() ? null : children)
        .createdAt(category.createdAt())
        .createdBy(category.createdBy())
        .updatedAt(category.updatedAt())
        .updatedBy(category.updatedBy())
        .build();
  }
}
