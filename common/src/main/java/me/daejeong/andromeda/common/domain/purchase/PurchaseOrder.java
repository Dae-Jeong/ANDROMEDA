package me.daejeong.andromeda.common.domain.purchase;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Supplier;

/** 발주서 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseOrder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 발주 번호 */
  @Column(nullable = false, unique = true)
  private String orderNumber;

  /** 공급사 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "supplier_id", nullable = false)
  private Supplier supplier;

  /** 발주 상태 (PENDING, APPROVED, REJECTED, RECEIVING, COMPLETED, CANCELLED) */
  @Column(nullable = false)
  private String status;

  /** 예상 배송일 */
  private LocalDate expectedDeliveryDate;

  /** 실제 입고일 */
  private LocalDate actualDeliveryDate;

  /** 발주 총액 */
  @Column(precision = 18, scale = 2)
  private BigDecimal totalAmount = BigDecimal.ZERO;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  /** 품목 목록 */
  @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<PurchaseOrderItem> items = new ArrayList<>();

  /** 승인자 ID */
  private Long approvedBy;

  /** 승인일시 */
  private LocalDateTime approvedAt;

  /** 반려 사유 */
  @Column(columnDefinition = "TEXT")
  private String rejectionReason;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 생성자 ID */
  @Column(nullable = false, updatable = false)
  private Long createdBy;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Builder
  public PurchaseOrder(
      String orderNumber,
      Supplier supplier,
      LocalDate expectedDeliveryDate,
      String notes,
      Long createdBy) {
    this.orderNumber = orderNumber;
    this.supplier = supplier;
    this.status = "PENDING";
    this.expectedDeliveryDate = expectedDeliveryDate;
    this.notes = notes;
    this.totalAmount = BigDecimal.ZERO;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void addItem(PurchaseOrderItem item) {
    this.items.add(item);
    recalculateTotalAmount();
  }

  public void removeItem(PurchaseOrderItem item) {
    this.items.remove(item);
    recalculateTotalAmount();
  }

  public void recalculateTotalAmount() {
    this.totalAmount =
        items.stream().map(PurchaseOrderItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public void approve(Long approvedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 발주서만 승인할 수 있습니다");
    }
    this.status = "APPROVED";
    this.approvedBy = approvedBy;
    this.approvedAt = LocalDateTime.now();
    this.updatedBy = approvedBy;
  }

  public void reject(String reason, Long rejectedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 발주서만 반려할 수 있습니다");
    }
    this.status = "REJECTED";
    this.rejectionReason = reason;
    this.updatedBy = rejectedBy;
  }

  public void startReceiving(Long updatedBy) {
    if (!"APPROVED".equals(this.status)) {
      throw new IllegalStateException("APPROVED 상태의 발주서만 입고를 시작할 수 있습니다");
    }
    this.status = "RECEIVING";
    this.updatedBy = updatedBy;
  }

  public void complete(LocalDate actualDeliveryDate, Long updatedBy) {
    this.status = "COMPLETED";
    this.actualDeliveryDate = actualDeliveryDate;
    this.updatedBy = updatedBy;
  }

  public void cancel(Long updatedBy) {
    if ("COMPLETED".equals(this.status)) {
      throw new IllegalStateException("완료된 발주서는 취소할 수 없습니다");
    }
    this.status = "CANCELLED";
    this.updatedBy = updatedBy;
  }

  public void update(
      Supplier supplier, LocalDate expectedDeliveryDate, String notes, Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 발주서만 수정할 수 있습니다");
    }
    this.supplier = supplier;
    this.expectedDeliveryDate = expectedDeliveryDate;
    this.notes = notes;
    this.updatedBy = updatedBy;
  }
}
