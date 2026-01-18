package me.daejeong.andromeda.common.domain.purchase;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Product;

/** 발주 품목 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseOrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 발주서 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "purchase_order_id", nullable = false)
  private PurchaseOrder purchaseOrder;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 발주 수량 (사용 단위 기준) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal quantity;

  /** 사용 단위 스냅샷 (주문 시점의 단위) */
  @Column(nullable = false)
  private String unitSnapshot;

  /** 변환 비율 스냅샷 (주문 시점의 변환율) */
  @Column(nullable = false, precision = 18, scale = 6)
  private BigDecimal conversionRateSnapshot;

  /** 기본 단위 환산 수량 */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal baseQuantity;

  /** 단위당 가격 */
  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal unitPrice;

  /** 품목 총액 */
  @Column(nullable = false, precision = 18, scale = 2)
  private BigDecimal amount;

  /** 입고된 수량 (기본 단위) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal receivedQuantity = BigDecimal.ZERO;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  @Builder
  public PurchaseOrderItem(
      PurchaseOrder purchaseOrder,
      Product product,
      BigDecimal quantity,
      String unitSnapshot,
      BigDecimal conversionRateSnapshot,
      BigDecimal unitPrice,
      String notes) {
    this.purchaseOrder = purchaseOrder;
    this.product = product;
    this.quantity = quantity;
    this.unitSnapshot = unitSnapshot;
    this.conversionRateSnapshot = conversionRateSnapshot;
    this.baseQuantity = quantity.multiply(conversionRateSnapshot);
    this.unitPrice = unitPrice;
    this.amount = quantity.multiply(unitPrice);
    this.receivedQuantity = BigDecimal.ZERO;
    this.notes = notes;
  }

  /** 미입고 수량 계산 */
  public BigDecimal getRemainingQuantity() {
    return baseQuantity.subtract(receivedQuantity);
  }

  /** 입고 처리 */
  public void receive(BigDecimal quantity) {
    BigDecimal newReceived = this.receivedQuantity.add(quantity);
    if (newReceived.compareTo(this.baseQuantity) > 0) {
      throw new IllegalStateException("입고 수량이 발주 수량을 초과할 수 없습니다");
    }
    this.receivedQuantity = newReceived;
  }

  /** 품목 수정 (PENDING 상태에서만) */
  public void update(
      BigDecimal quantity,
      String unitSnapshot,
      BigDecimal conversionRateSnapshot,
      BigDecimal unitPrice,
      String notes) {
    this.quantity = quantity;
    this.unitSnapshot = unitSnapshot;
    this.conversionRateSnapshot = conversionRateSnapshot;
    this.baseQuantity = quantity.multiply(conversionRateSnapshot);
    this.unitPrice = unitPrice;
    this.amount = quantity.multiply(unitPrice);
    this.notes = notes;
  }

  /** 완전 입고 여부 */
  public boolean isFullyReceived() {
    return receivedQuantity.compareTo(baseQuantity) >= 0;
  }
}
