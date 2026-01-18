package me.daejeong.andromeda.common.domain.outbound;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.domain.user.User;

/** 패킹 작업 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PackingTask {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 작업 번호 */
  @Column(nullable = false, unique = true)
  private String taskNumber;

  /** 피킹 작업 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "picking_task_id", nullable = false)
  private PickingTask pickingTask;

  /** 판매 주문 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sales_order_id", nullable = false)
  private SalesOrder salesOrder;

  /** 작업 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED) */
  @Column(nullable = false)
  private String status;

  /** 우선순위 */
  @Column(nullable = false)
  private Integer priority = 5;

  /** 패커 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "packer_id")
  private User packer;

  /** 포장 박스 수 */
  private Integer boxCount;

  /** 총 중량 */
  @Column(precision = 10, scale = 2)
  private BigDecimal totalWeight;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  /** 할당일시 */
  private LocalDateTime assignedAt;

  /** 시작일시 */
  private LocalDateTime startedAt;

  /** 완료일시 */
  private LocalDateTime completedAt;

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
  public PackingTask(
      String taskNumber,
      PickingTask pickingTask,
      SalesOrder salesOrder,
      Integer priority,
      String notes,
      Long createdBy) {
    this.taskNumber = taskNumber;
    this.pickingTask = pickingTask;
    this.salesOrder = salesOrder;
    this.status = "PENDING";
    this.priority = priority != null ? priority : 5;
    this.notes = notes;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void assign(User packer, Long updatedBy) {
    if ("IN_PROGRESS".equals(this.status) || "COMPLETED".equals(this.status)) {
      throw new IllegalStateException("진행 중이거나 완료된 작업은 재할당할 수 없습니다");
    }
    this.packer = packer;
    this.status = "ASSIGNED";
    this.assignedAt = LocalDateTime.now();
    this.updatedBy = updatedBy;
  }

  public void start(Long updatedBy) {
    if (!"ASSIGNED".equals(this.status)) {
      throw new IllegalStateException("ASSIGNED 상태의 작업만 시작할 수 있습니다");
    }
    this.status = "IN_PROGRESS";
    this.startedAt = LocalDateTime.now();
    this.updatedBy = updatedBy;
  }

  public void complete(Integer boxCount, BigDecimal totalWeight, String notes, Long updatedBy) {
    if (!"IN_PROGRESS".equals(this.status)) {
      throw new IllegalStateException("IN_PROGRESS 상태의 작업만 완료할 수 있습니다");
    }
    this.status = "COMPLETED";
    this.boxCount = boxCount;
    this.totalWeight = totalWeight;
    if (notes != null) {
      this.notes = notes;
    }
    this.completedAt = LocalDateTime.now();
    this.updatedBy = updatedBy;
  }

  public void cancel(Long updatedBy) {
    if ("COMPLETED".equals(this.status)) {
      throw new IllegalStateException("완료된 작업은 취소할 수 없습니다");
    }
    this.status = "CANCELLED";
    this.updatedBy = updatedBy;
  }
}
