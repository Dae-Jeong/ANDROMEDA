package me.daejeong.andromeda.common.domain.product;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 제품 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 코드 */
  @Column(nullable = false, unique = true)
  private String code;

  /** 제품 이름 */
  @Column(nullable = false)
  private String name;

  /** 카테고리 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "category_id")
  private Category category;

  /** 기본 단위 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "base_unit_code")
  private Unit baseUnit;

  /** 제품 설명 */
  private String description;

  /** 제조사 */
  private String manufacturer;

  /** 원산지 */
  private String origin;

  /** SKU */
  private String sku;

  /** 활성 여부 */
  @Column(nullable = false)
  private Boolean active = true;

  /** 제품-단위 매핑 (복수 단위 지원) */
  @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<ProductUnit> productUnits = new ArrayList<>();

  /** 바코드 목록 */
  @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Barcode> barcodes = new ArrayList<>();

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
  public Product(
      String code,
      String name,
      Category category,
      Unit baseUnit,
      String description,
      String manufacturer,
      String origin,
      String sku,
      Long createdBy) {
    this.code = code;
    this.name = name;
    this.category = category;
    this.baseUnit = baseUnit;
    this.description = description;
    this.manufacturer = manufacturer;
    this.origin = origin;
    this.sku = sku;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(
      String name,
      Category category,
      Unit baseUnit,
      String description,
      String manufacturer,
      String origin,
      String sku,
      Long updatedBy) {
    this.name = name;
    this.category = category;
    this.baseUnit = baseUnit;
    this.description = description;
    this.manufacturer = manufacturer;
    this.origin = origin;
    this.sku = sku;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }

  public void activate(Long updatedBy) {
    this.active = true;
    this.updatedBy = updatedBy;
  }
}
