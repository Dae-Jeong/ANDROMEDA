package me.daejeong.andromeda.api.service.product.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import me.daejeong.andromeda.api.dto.request.product.CreateCategoryRequest;
import me.daejeong.andromeda.api.dto.request.product.UpdateCategoryRequest;
import me.daejeong.andromeda.api.dto.response.product.CategoryResponse;
import me.daejeong.andromeda.api.dto.response.product.ProductResponse;
import me.daejeong.andromeda.api.dto.search.CategorySearchCriteria;
import me.daejeong.andromeda.api.service.product.CategoryService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockCategoryService implements CategoryService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, CategoryResponse> categories = new ConcurrentHashMap<>();

  public MockCategoryService() {
    initMockData();
  }

  private void initMockData() {
    categories.put(
        1L,
        CategoryResponse.builder()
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
        CategoryResponse.builder()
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
        CategoryResponse.builder()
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
        CategoryResponse.builder()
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
  public List<CategoryResponse> getCategories(
      CategorySearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(categories.values());
  }

  @Override
  public CategoryResponse getCategory(Long id, RequestContext context) {
    return categories.get(id);
  }

  @Override
  public CategoryResponse createCategory(CreateCategoryRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    CategoryResponse parent =
        request.parentCategoryId() != null ? categories.get(request.parentCategoryId()) : null;

    CategoryResponse category =
        CategoryResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .parentCategoryId(request.parentCategoryId())
            .parentCategoryName(parent != null ? parent.name() : null)
            .description(request.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();

    categories.put(id, category);
    return category;
  }

  @Override
  public CategoryResponse updateCategory(
      Long id, UpdateCategoryRequest request, RequestContext context) {
    CategoryResponse existing = categories.get(id);
    if (existing == null) return null;

    CategoryResponse parent =
        request.parentCategoryId() != null
            ? categories.get(request.parentCategoryId())
            : (existing.parentCategoryId() != null
                ? categories.get(existing.parentCategoryId())
                : null);

    CategoryResponse updated =
        CategoryResponse.builder()
            .id(id)
            .code(existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .parentCategoryId(
                request.parentCategoryId() != null
                    ? request.parentCategoryId()
                    : existing.parentCategoryId())
            .parentCategoryName(parent != null ? parent.name() : null)
            .description(
                request.description() != null ? request.description() : existing.description())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();

    categories.put(id, updated);
    return updated;
  }

  @Override
  public void deleteCategory(Long id, RequestContext context) {
    categories.remove(id);
  }

  @Override
  public List<CategoryResponse> getChildCategories(Long id, RequestContext context) {
    return categories.values().stream()
        .filter(c -> id.equals(c.parentCategoryId()))
        .collect(Collectors.toList());
  }

  @Override
  public List<ProductResponse> getCategoryProducts(
      Long id, CursorPageRequest page, RequestContext context) {
    return List.of();
  }

  @Override
  public List<CategoryResponse> getCategoryTree(RequestContext context) {
    // 최상위 카테고리만 조회 후 children 구성
    return categories.values().stream()
        .filter(c -> c.parentCategoryId() == null)
        .map(this::buildTreeNode)
        .collect(Collectors.toList());
  }

  @Override
  public CategoryResponse moveCategory(Long id, Long newParentId, RequestContext context) {
    CategoryResponse existing = categories.get(id);
    if (existing == null) return null;

    CategoryResponse newParent = newParentId != null ? categories.get(newParentId) : null;

    CategoryResponse updated =
        CategoryResponse.builder()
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

  private CategoryResponse buildTreeNode(CategoryResponse category) {
    List<CategoryResponse> children =
        categories.values().stream()
            .filter(c -> category.id().equals(c.parentCategoryId()))
            .map(this::buildTreeNode)
            .collect(Collectors.toList());

    return CategoryResponse.builder()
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
