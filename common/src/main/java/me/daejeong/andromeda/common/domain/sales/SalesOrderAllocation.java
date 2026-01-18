package me.daejeong.andromeda.common.domain.sales;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.Lot;

/** 판매 주문 품목의 LOT 할당 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SalesOrderAllocation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 판매 주문 품목 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sales_order_item_id", nullable = false)
  private SalesOrderItem salesOrderItem;

  /** LOT */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lot_id", nullable = false)
  private Lot lot;

  /** 로케이션 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id", nullable = false)
  private Location location;

  /** 할당 수량 (기본 단위) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal allocatedQuantity;

  /** 피킹 완료 여부 */
  @Column(nullable = false)
  private Boolean picked = false;

  /** 피킹 순서 */
  private Integer pickingOrder;

  /** 피킹 완료일시 */
  private LocalDateTime pickedAt;

  /** 피킹 완료자 ID */
  private Long pickedBy;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 생성자 ID */
  @Column(nullable = false, updatable = false)
  private Long createdBy;

  @Builder
  public SalesOrderAllocation(
      SalesOrderItem salesOrderItem,
      Lot lot,
      Location location,
      BigDecimal allocatedQuantity,
      Integer pickingOrder,
      Long createdBy) {
    this.salesOrderItem = salesOrderItem;
    this.lot = lot;
    this.location = location;
    this.allocatedQuantity = allocatedQuantity;
    this.pickingOrder = pickingOrder;
    this.picked = false;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  /** 피킹 완료 처리 */
  public void markAsPicked(Long pickedBy) {
    if (this.picked) {
      throw new IllegalStateException("이미 피킹 완료된 할당입니다");
    }
    this.picked = true;
    this.pickedAt = LocalDateTime.now();
    this.pickedBy = pickedBy;
  }

  /** 피킹 취소 */
  public void cancelPicking() {
    if (!this.picked) {
      throw new IllegalStateException("피킹되지 않은 할당입니다");
    }
    this.picked = false;
    this.pickedAt = null;
    this.pickedBy = null;
  }
}
