package me.daejeong.andromeda.common.domain.sales;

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
import me.daejeong.andromeda.common.domain.partner.Customer;

/** 판매 주문 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SalesOrder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 주문 번호 */
  @Column(nullable = false, unique = true)
  private String orderNumber;

  /** 고객 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  /** 주문 상태 (PENDING, CONFIRMED, PICKING, PACKING, SHIPPED, DELIVERED, CANCELLED) */
  @Column(nullable = false)
  private String status;

  /** 요청 배송일 */
  private LocalDate requestedDeliveryDate;

  /** 배송 주소 */
  @Column(columnDefinition = "TEXT")
  private String deliveryAddress;

  /** 주문 총액 */
  @Column(precision = 18, scale = 2)
  private BigDecimal totalAmount = BigDecimal.ZERO;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  /** 품목 목록 */
  @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<SalesOrderItem> items = new ArrayList<>();

  /** 확정자 ID */
  private Long confirmedBy;

  /** 확정일시 */
  private LocalDateTime confirmedAt;

  /** 취소 사유 */
  @Column(columnDefinition = "TEXT")
  private String cancellationReason;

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
  public SalesOrder(
      String orderNumber,
      Customer customer,
      LocalDate requestedDeliveryDate,
      String deliveryAddress,
      String notes,
      Long createdBy) {
    this.orderNumber = orderNumber;
    this.customer = customer;
    this.status = "PENDING";
    this.requestedDeliveryDate = requestedDeliveryDate;
    this.deliveryAddress = deliveryAddress;
    this.notes = notes;
    this.totalAmount = BigDecimal.ZERO;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void addItem(SalesOrderItem item) {
    this.items.add(item);
    recalculateTotalAmount();
  }

  public void removeItem(SalesOrderItem item) {
    this.items.remove(item);
    recalculateTotalAmount();
  }

  public void recalculateTotalAmount() {
    this.totalAmount =
        items.stream().map(SalesOrderItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public void confirm(Long confirmedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 주문만 확정할 수 있습니다");
    }
    this.status = "CONFIRMED";
    this.confirmedBy = confirmedBy;
    this.confirmedAt = LocalDateTime.now();
    this.updatedBy = confirmedBy;
  }

  public void startPicking(Long updatedBy) {
    if (!"CONFIRMED".equals(this.status)) {
      throw new IllegalStateException("CONFIRMED 상태의 주문만 피킹을 시작할 수 있습니다");
    }
    this.status = "PICKING";
    this.updatedBy = updatedBy;
  }

  public void startPacking(Long updatedBy) {
    if (!"PICKING".equals(this.status)) {
      throw new IllegalStateException("PICKING 상태의 주문만 패킹을 시작할 수 있습니다");
    }
    this.status = "PACKING";
    this.updatedBy = updatedBy;
  }

  public void ship(Long updatedBy) {
    if (!"PACKING".equals(this.status)) {
      throw new IllegalStateException("PACKING 상태의 주문만 발송할 수 있습니다");
    }
    this.status = "SHIPPED";
    this.updatedBy = updatedBy;
  }

  public void deliver(Long updatedBy) {
    if (!"SHIPPED".equals(this.status)) {
      throw new IllegalStateException("SHIPPED 상태의 주문만 배송 완료할 수 있습니다");
    }
    this.status = "DELIVERED";
    this.updatedBy = updatedBy;
  }

  public void cancel(String reason, Long updatedBy) {
    if ("SHIPPED".equals(this.status) || "DELIVERED".equals(this.status)) {
      throw new IllegalStateException("발송 후에는 취소할 수 없습니다");
    }
    if ("PICKING".equals(this.status) || "PACKING".equals(this.status)) {
      throw new IllegalStateException("피킹/패킹 진행 중에는 취소할 수 없습니다");
    }
    this.status = "CANCELLED";
    this.cancellationReason = reason;
    this.updatedBy = updatedBy;
  }

  public void update(
      Customer customer,
      LocalDate requestedDeliveryDate,
      String deliveryAddress,
      String notes,
      Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 주문만 수정할 수 있습니다");
    }
    this.customer = customer;
    this.requestedDeliveryDate = requestedDeliveryDate;
    this.deliveryAddress = deliveryAddress;
    this.notes = notes;
    this.updatedBy = updatedBy;
  }
}
