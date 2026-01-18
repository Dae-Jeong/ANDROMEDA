package me.daejeong.andromeda.common.fixture;

import java.time.LocalDateTime;
import me.daejeong.andromeda.common.domain.product.Category;
import me.daejeong.andromeda.common.dto.product.CategoryInfo;
import me.daejeong.andromeda.common.dto.product.CreateCategoryCommand;
import me.daejeong.andromeda.common.dto.product.UpdateCategoryCommand;

/** Category 테스트 픽스처 */
public class CategoryFixture {

  /** 전자제품 카테고리 생성 */
  public static Category electronicsCategory() {
    return Category.builder()
        .code("ELEC")
        .name("전자제품")
        .description("전자제품 카테고리")
        .createdBy(1L)
        .build();
  }

  /** 식품 카테고리 생성 */
  public static Category foodCategory() {
    return Category.builder().code("FOOD").name("식품").description("식품 카테고리").createdBy(1L).build();
  }

  /** 하위 카테고리 생성 */
  public static Category childCategory(Category parent) {
    return Category.builder()
        .code("PHONE")
        .name("스마트폰")
        .parentCategory(parent)
        .description("스마트폰 카테고리")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 카테고리 생성 */
  public static Category category(String code, String name, Category parent) {
    return Category.builder().code(code).name(name).parentCategory(parent).createdBy(1L).build();
  }

  /** CategoryInfo 생성 */
  public static CategoryInfo categoryInfo() {
    return CategoryInfo.builder()
        .id(1L)
        .code("ELEC")
        .name("전자제품")
        .description("전자제품 카테고리")
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** CategoryInfo 생성 (커스텀) */
  public static CategoryInfo categoryInfo(Long id, String code, String name) {
    return CategoryInfo.builder()
        .id(id)
        .code(code)
        .name(name)
        .active(true)
        .createdAt(LocalDateTime.now())
        .createdBy(1L)
        .build();
  }

  /** 카테고리 생성 커맨드 */
  public static CreateCategoryCommand createCategoryCommand() {
    return CreateCategoryCommand.builder()
        .code("NEW_CAT")
        .name("새 카테고리")
        .description("새 카테고리 설명")
        .build();
  }

  /** 하위 카테고리 생성 커맨드 */
  public static CreateCategoryCommand createChildCategoryCommand(Long parentId) {
    return CreateCategoryCommand.builder()
        .code("CHILD_CAT")
        .name("하위 카테고리")
        .parentCategoryId(parentId)
        .description("하위 카테고리 설명")
        .build();
  }

  /** 카테고리 수정 커맨드 */
  public static UpdateCategoryCommand updateCategoryCommand() {
    return UpdateCategoryCommand.builder()
        .name("수정된 카테고리")
        .description("수정된 설명")
        .active(true)
        .build();
  }

  /** 카테고리 수정 커맨드 (상위 카테고리 변경) */
  public static UpdateCategoryCommand updateCategoryCommand(Long newParentId) {
    return UpdateCategoryCommand.builder()
        .name("수정된 카테고리")
        .parentCategoryId(newParentId)
        .description("수정된 설명")
        .active(true)
        .build();
  }
}
