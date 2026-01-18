package me.daejeong.andromeda.common.domain.product;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 제품-단위 매핑 (복수 단위 지원) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductUnit {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 단위 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "unit_code", nullable = false)
  private Unit unit;

  /** 기본 단위 대비 변환 비율 (예: 1BOX = 12EA → conversionRate = 12) */
  @Column(nullable = false, precision = 18, scale = 6)
  private BigDecimal conversionRate;

  /** 기본 판매 단위 여부 */
  @Column(nullable = false)
  private Boolean isDefaultSalesUnit = false;

  /** 기본 구매 단위 여부 */
  @Column(nullable = false)
  private Boolean isDefaultPurchaseUnit = false;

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
  public ProductUnit(
      Product product,
      Unit unit,
      BigDecimal conversionRate,
      Boolean isDefaultSalesUnit,
      Boolean isDefaultPurchaseUnit,
      Long createdBy) {
    this.product = product;
    this.unit = unit;
    this.conversionRate = conversionRate;
    this.isDefaultSalesUnit = isDefaultSalesUnit != null ? isDefaultSalesUnit : false;
    this.isDefaultPurchaseUnit = isDefaultPurchaseUnit != null ? isDefaultPurchaseUnit : false;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(
      BigDecimal conversionRate,
      Boolean isDefaultSalesUnit,
      Boolean isDefaultPurchaseUnit,
      Long updatedBy) {
    this.conversionRate = conversionRate;
    this.isDefaultSalesUnit = isDefaultSalesUnit;
    this.isDefaultPurchaseUnit = isDefaultPurchaseUnit;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
