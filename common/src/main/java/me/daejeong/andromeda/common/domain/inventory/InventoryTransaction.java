package me.daejeong.andromeda.common.domain.inventory;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Product;

/** 재고 트랜잭션 (이력) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryTransaction {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** LOT */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lot_id")
  private Lot lot;

  /** 로케이션 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id")
  private Location location;

  /** 트랜잭션 유형 (INBOUND, OUTBOUND, ADJUSTMENT, TRANSFER, RESERVE, RELEASE) */
  @Column(nullable = false)
  private String transactionType;

  /** 수량 변화 (양수: 증가, 음수: 감소) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal quantityChange;

  /** 트랜잭션 후 수량 */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal quantityAfter;

  /** 참조 유형 (PURCHASE_ORDER, SALES_ORDER, ADJUSTMENT 등) */
  private String referenceType;

  /** 참조 ID */
  private Long referenceId;

  /** 사유 */
  @Column(columnDefinition = "TEXT")
  private String reason;

  /** 트랜잭션 일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime transactionAt;

  /** 생성자 ID */
  @Column(nullable = false, updatable = false)
  private Long createdBy;

  @Builder
  public InventoryTransaction(
      Product product,
      Lot lot,
      Location location,
      String transactionType,
      BigDecimal quantityChange,
      BigDecimal quantityAfter,
      String referenceType,
      Long referenceId,
      String reason,
      Long createdBy) {
    this.product = product;
    this.lot = lot;
    this.location = location;
    this.transactionType = transactionType;
    this.quantityChange = quantityChange;
    this.quantityAfter = quantityAfter;
    this.referenceType = referenceType;
    this.referenceId = referenceId;
    this.reason = reason;
    this.transactionAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }
}
