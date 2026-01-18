package me.daejeong.andromeda.common.domain.inventory;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.product.Product;

/** LOT (제품 배치) */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Lot {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** LOT 번호 */
  @Column(nullable = false)
  private String lotNumber;

  /** 제조일 */
  private LocalDate manufactureDate;

  /** 유통기한 */
  private LocalDate expirationDate;

  /** 공급사 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  /** 메모 */
  @Column(columnDefinition = "TEXT")
  private String notes;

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
  public Lot(
      Product product,
      String lotNumber,
      LocalDate manufactureDate,
      LocalDate expirationDate,
      Supplier supplier,
      String notes,
      Long createdBy) {
    this.product = product;
    this.lotNumber = lotNumber;
    this.manufactureDate = manufactureDate;
    this.expirationDate = expirationDate;
    this.supplier = supplier;
    this.notes = notes;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void update(
      LocalDate manufactureDate,
      LocalDate expirationDate,
      Supplier supplier,
      String notes,
      Long updatedBy) {
    this.manufactureDate = manufactureDate;
    this.expirationDate = expirationDate;
    this.supplier = supplier;
    this.notes = notes;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }

  /** 유통기한이 지났는지 확인 */
  public boolean isExpired() {
    return expirationDate != null && expirationDate.isBefore(LocalDate.now());
  }

  /** 유통기한 임박 여부 (기본 30일) */
  public boolean isExpiringSoon(int days) {
    if (expirationDate == null) return false;
    return expirationDate.isBefore(LocalDate.now().plusDays(days));
  }
}
