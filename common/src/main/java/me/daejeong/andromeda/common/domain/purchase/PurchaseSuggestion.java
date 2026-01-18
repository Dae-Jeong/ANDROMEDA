package me.daejeong.andromeda.common.domain.purchase;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.product.Product;

/** 발주 제안 (재고 부족 기반 자동 생성) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseSuggestion {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 권장 공급사 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  /** 현재 재고 수량 */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal currentQuantity;

  /** 발주점 */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal reorderPoint;

  /** 권장 발주 수량 */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal suggestedQuantity;

  /** 상태 (PENDING, APPROVED, REJECTED, ORDERED) */
  @Column(nullable = false)
  private String status;

  /** 연결된 발주서 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "purchase_order_id")
  private PurchaseOrder purchaseOrder;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Builder
  public PurchaseSuggestion(
      Product product,
      Supplier supplier,
      BigDecimal currentQuantity,
      BigDecimal reorderPoint,
      BigDecimal suggestedQuantity) {
    this.product = product;
    this.supplier = supplier;
    this.currentQuantity = currentQuantity;
    this.reorderPoint = reorderPoint;
    this.suggestedQuantity = suggestedQuantity;
    this.status = "PENDING";
    this.createdAt = LocalDateTime.now();
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void approve(Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 제안만 승인할 수 있습니다");
    }
    this.status = "APPROVED";
    this.updatedBy = updatedBy;
  }

  public void reject(Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 제안만 반려할 수 있습니다");
    }
    this.status = "REJECTED";
    this.updatedBy = updatedBy;
  }

  public void linkPurchaseOrder(PurchaseOrder purchaseOrder, Long updatedBy) {
    this.purchaseOrder = purchaseOrder;
    this.status = "ORDERED";
    this.updatedBy = updatedBy;
  }
}
