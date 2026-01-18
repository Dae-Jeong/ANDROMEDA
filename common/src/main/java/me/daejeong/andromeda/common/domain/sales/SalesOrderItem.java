package me.daejeong.andromeda.common.domain.sales;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Product;

/** 판매 주문 품목 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SalesOrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 판매 주문 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sales_order_id", nullable = false)
  private SalesOrder salesOrder;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 주문 수량 (사용 단위 기준) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal quantity;

  /** 사용 단위 스냅샷 */
  @Column(nullable = false)
  private String unitSnapshot;

  /** 변환 비율 스냅샷 */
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

  /** 출고된 수량 (기본 단위) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal shippedQuantity = BigDecimal.ZERO;

  /** LOT 할당 목록 */
  @OneToMany(mappedBy = "salesOrderItem", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SalesOrderAllocation> allocations = new ArrayList<>();

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  @Builder
  public SalesOrderItem(
      SalesOrder salesOrder,
      Product product,
      BigDecimal quantity,
      String unitSnapshot,
      BigDecimal conversionRateSnapshot,
      BigDecimal unitPrice,
      String notes) {
    this.salesOrder = salesOrder;
    this.product = product;
    this.quantity = quantity;
    this.unitSnapshot = unitSnapshot;
    this.conversionRateSnapshot = conversionRateSnapshot;
    this.baseQuantity = quantity.multiply(conversionRateSnapshot);
    this.unitPrice = unitPrice;
    this.amount = quantity.multiply(unitPrice);
    this.shippedQuantity = BigDecimal.ZERO;
    this.notes = notes;
  }

  /** 미출고 수량 계산 */
  public BigDecimal getRemainingQuantity() {
    return baseQuantity.subtract(shippedQuantity);
  }

  /** 출고 처리 */
  public void ship(BigDecimal quantity) {
    BigDecimal newShipped = this.shippedQuantity.add(quantity);
    if (newShipped.compareTo(this.baseQuantity) > 0) {
      throw new IllegalStateException("출고 수량이 주문 수량을 초과할 수 없습니다");
    }
    this.shippedQuantity = newShipped;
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

  /** 완전 출고 여부 */
  public boolean isFullyShipped() {
    return shippedQuantity.compareTo(baseQuantity) >= 0;
  }

  /** 할당 추가 */
  public void addAllocation(SalesOrderAllocation allocation) {
    this.allocations.add(allocation);
  }

  /** 할당 제거 */
  public void removeAllocation(SalesOrderAllocation allocation) {
    this.allocations.remove(allocation);
  }
}
