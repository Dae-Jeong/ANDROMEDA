package me.daejeong.andromeda.common.domain.inventory;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Product;

/** 재고 수준 설정 (Product + Location 별 안전재고, 발주점 등) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StockLevel {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 로케이션 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id", nullable = false)
  private Location location;

  /** 최소 재고 수준 (안전재고) */
  @Column(precision = 18, scale = 4)
  private BigDecimal minQuantity;

  /** 최대 재고 수준 */
  @Column(precision = 18, scale = 4)
  private BigDecimal maxQuantity;

  /** 발주점 (이 수량 이하면 발주 권장) */
  @Column(precision = 18, scale = 4)
  private BigDecimal reorderPoint;

  /** 발주 수량 */
  @Column(precision = 18, scale = 4)
  private BigDecimal reorderQuantity;

  /** 재고 보충 전략 (FIFO, LIFO, FEFO 등) */
  private String replenishmentStrategy;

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
  public StockLevel(
      Product product,
      Location location,
      BigDecimal minQuantity,
      BigDecimal maxQuantity,
      BigDecimal reorderPoint,
      BigDecimal reorderQuantity,
      String replenishmentStrategy,
      Long createdBy) {
    this.product = product;
    this.location = location;
    this.minQuantity = minQuantity;
    this.maxQuantity = maxQuantity;
    this.reorderPoint = reorderPoint;
    this.reorderQuantity = reorderQuantity;
    this.replenishmentStrategy = replenishmentStrategy;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(
      BigDecimal minQuantity,
      BigDecimal maxQuantity,
      BigDecimal reorderPoint,
      BigDecimal reorderQuantity,
      String replenishmentStrategy,
      Long updatedBy) {
    this.minQuantity = minQuantity;
    this.maxQuantity = maxQuantity;
    this.reorderPoint = reorderPoint;
    this.reorderQuantity = reorderQuantity;
    this.replenishmentStrategy = replenishmentStrategy;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
