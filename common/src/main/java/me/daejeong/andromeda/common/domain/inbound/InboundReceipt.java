package me.daejeong.andromeda.common.domain.inbound;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Supplier;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrder;

/** 입고 접수 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InboundReceipt {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 입고 번호 */
  @Column(nullable = false, unique = true)
  private String receiptNumber;

  /** 발주서 (선택적) */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "purchase_order_id")
  private PurchaseOrder purchaseOrder;

  /** 공급사 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "supplier_id", nullable = false)
  private Supplier supplier;

  /** 입고 상태 (PENDING, INSPECTING, INSPECTED, COMPLETED, CANCELLED) */
  @Column(nullable = false)
  private String status;

  /** 입고일 */
  private LocalDate receivedDate;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  /** 품목 목록 */
  @OneToMany(mappedBy = "inboundReceipt", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<InboundReceiptItem> items = new ArrayList<>();

  /** 검수자 ID */
  private Long inspectedBy;

  /** 검수일시 */
  private LocalDateTime inspectedAt;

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
  public InboundReceipt(
      String receiptNumber,
      PurchaseOrder purchaseOrder,
      Supplier supplier,
      LocalDate receivedDate,
      String notes,
      Long createdBy) {
    this.receiptNumber = receiptNumber;
    this.purchaseOrder = purchaseOrder;
    this.supplier = supplier;
    this.status = "PENDING";
    this.receivedDate = receivedDate;
    this.notes = notes;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void addItem(InboundReceiptItem item) {
    this.items.add(item);
  }

  public void startInspection(Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 입고만 검수를 시작할 수 있습니다");
    }
    this.status = "INSPECTING";
    this.updatedBy = updatedBy;
  }

  public void completeInspection(Long inspectedBy) {
    if (!"INSPECTING".equals(this.status)) {
      throw new IllegalStateException("INSPECTING 상태의 입고만 검수를 완료할 수 있습니다");
    }
    this.status = "INSPECTED";
    this.inspectedBy = inspectedBy;
    this.inspectedAt = LocalDateTime.now();
    this.updatedBy = inspectedBy;
  }

  public void complete(Long updatedBy) {
    if (!"INSPECTED".equals(this.status)) {
      throw new IllegalStateException("INSPECTED 상태의 입고만 완료할 수 있습니다");
    }
    this.status = "COMPLETED";
    this.updatedBy = updatedBy;
  }

  public void cancel(Long updatedBy) {
    if ("COMPLETED".equals(this.status)) {
      throw new IllegalStateException("완료된 입고는 취소할 수 없습니다");
    }
    this.status = "CANCELLED";
    this.updatedBy = updatedBy;
  }

  public void update(Supplier supplier, LocalDate receivedDate, String notes, Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 입고만 수정할 수 있습니다");
    }
    this.supplier = supplier;
    this.receivedDate = receivedDate;
    this.notes = notes;
    this.updatedBy = updatedBy;
  }
}
