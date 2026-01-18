package me.daejeong.andromeda.common.domain.product;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 카테고리 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 카테고리 코드 */
  @Column(nullable = false, unique = true)
  private String code;

  /** 카테고리 이름 */
  @Column(nullable = false)
  private String name;

  /** 상위 카테고리 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_category_id")
  private Category parentCategory;

  /** 하위 카테고리 목록 */
  @OneToMany(mappedBy = "parentCategory")
  private List<Category> children = new ArrayList<>();

  /** 설명 */
  private String description;

  /** 활성 여부 */
  @Column(nullable = false)
  private Boolean active = true;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 생성자 ID */
  @Column(updatable = false)
  private Long createdBy;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Builder
  public Category(
      String code, String name, Category parentCategory, String description, Long createdBy) {
    this.code = code;
    this.name = name;
    this.parentCategory = parentCategory;
    this.description = description;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(String name, Category parentCategory, String description, Long updatedBy) {
    this.name = name;
    this.parentCategory = parentCategory;
    this.description = description;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
