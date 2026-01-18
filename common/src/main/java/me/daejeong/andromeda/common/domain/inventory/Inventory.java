package me.daejeong.andromeda.common.domain.inventory;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Product;

/** 재고 (Product + LOT + Location 조합) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** LOT */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lot_id", nullable = false)
  private Lot lot;

  /** 로케이션 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id", nullable = false)
  private Location location;

  /** 총 수량 (기본 단위) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal quantity = BigDecimal.ZERO;

  /** 예약 수량 (출고 예정) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal reservedQuantity = BigDecimal.ZERO;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Builder
  public Inventory(Product product, Lot lot, Location location) {
    this.product = product;
    this.lot = lot;
    this.location = location;
    this.quantity = BigDecimal.ZERO;
    this.reservedQuantity = BigDecimal.ZERO;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  /** 가용 수량 계산 */
  public BigDecimal getAvailableQuantity() {
    return quantity.subtract(reservedQuantity);
  }

  /** 재고 증가 (입고) */
  public void increaseQuantity(BigDecimal amount, Long updatedBy) {
    this.quantity = this.quantity.add(amount);
    this.updatedBy = updatedBy;
  }

  /** 재고 감소 (출고) */
  public void decreaseQuantity(BigDecimal amount, Long updatedBy) {
    if (this.quantity.compareTo(amount) < 0) {
      throw new IllegalStateException("재고가 부족합니다");
    }
    this.quantity = this.quantity.subtract(amount);
    this.updatedBy = updatedBy;
  }

  /** 예약 수량 증가 */
  public void reserve(BigDecimal amount, Long updatedBy) {
    if (getAvailableQuantity().compareTo(amount) < 0) {
      throw new IllegalStateException("가용 재고가 부족합니다");
    }
    this.reservedQuantity = this.reservedQuantity.add(amount);
    this.updatedBy = updatedBy;
  }

  /** 예약 해제 */
  public void releaseReservation(BigDecimal amount, Long updatedBy) {
    if (this.reservedQuantity.compareTo(amount) < 0) {
      throw new IllegalStateException("예약 수량이 부족합니다");
    }
    this.reservedQuantity = this.reservedQuantity.subtract(amount);
    this.updatedBy = updatedBy;
  }

  /** 예약 수량 차감 (실제 출고) */
  public void confirmReservation(BigDecimal amount, Long updatedBy) {
    if (this.reservedQuantity.compareTo(amount) < 0) {
      throw new IllegalStateException("예약 수량이 부족합니다");
    }
    if (this.quantity.compareTo(amount) < 0) {
      throw new IllegalStateException("재고가 부족합니다");
    }
    this.reservedQuantity = this.reservedQuantity.subtract(amount);
    this.quantity = this.quantity.subtract(amount);
    this.updatedBy = updatedBy;
  }
}
