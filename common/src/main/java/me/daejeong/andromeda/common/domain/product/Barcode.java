package me.daejeong.andromeda.common.domain.product;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 바코드 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Barcode {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 바코드 값 */
  @Column(nullable = false, unique = true)
  private String barcode;

  /** 바코드 타입 (EAN13, UPC, CODE128 등) */
  @Column(nullable = false)
  private String barcodeType;

  /** 기본 바코드 여부 */
  @Column(nullable = false)
  private Boolean isPrimary = false;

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
  public Barcode(
      Product product, String barcode, String barcodeType, Boolean isPrimary, Long createdBy) {
    this.product = product;
    this.barcode = barcode;
    this.barcodeType = barcodeType;
    this.isPrimary = isPrimary != null ? isPrimary : false;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void setPrimary(Boolean isPrimary, Long updatedBy) {
    this.isPrimary = isPrimary;
    this.updatedBy = updatedBy;
  }

  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
