package me.daejeong.andromeda.common.domain.outbound;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.partner.Customer;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;

/** 출고 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboundShipment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 출고 번호 */
  @Column(nullable = false, unique = true)
  private String shipmentNumber;

  /** 판매 주문 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sales_order_id", nullable = false)
  private SalesOrder salesOrder;

  /** 고객 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id", nullable = false)
  private Customer customer;

  /** 출고 상태 (PENDING, PICKING, PACKING, SHIPPED, DELIVERED, CANCELLED) */
  @Column(nullable = false)
  private String status;

  /** 운송사 */
  private String carrier;

  /** 송장 번호 */
  private String trackingNumber;

  /** 배송 주소 */
  @Column(columnDefinition = "TEXT")
  private String deliveryAddress;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  /** 품목 목록 */
  @OneToMany(mappedBy = "outboundShipment", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OutboundShipmentItem> items = new ArrayList<>();

  /** 출고일시 */
  private LocalDateTime shippedAt;

  /** 출고자 ID */
  private Long shippedBy;

  /** 배송 완료일시 */
  private LocalDateTime deliveredAt;

  /** 수령인 */
  private String receivedBy;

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
  public OutboundShipment(
      String shipmentNumber,
      SalesOrder salesOrder,
      Customer customer,
      String deliveryAddress,
      String notes,
      Long createdBy) {
    this.shipmentNumber = shipmentNumber;
    this.salesOrder = salesOrder;
    this.customer = customer;
    this.status = "PENDING";
    this.deliveryAddress = deliveryAddress;
    this.notes = notes;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  public void addItem(OutboundShipmentItem item) {
    this.items.add(item);
  }

  public void startPicking(Long updatedBy) {
    if (!"PENDING".equals(this.status)) {
      throw new IllegalStateException("PENDING 상태의 출고만 피킹을 시작할 수 있습니다");
    }
    this.status = "PICKING";
    this.updatedBy = updatedBy;
  }

  public void startPacking(Long updatedBy) {
    if (!"PICKING".equals(this.status)) {
      throw new IllegalStateException("PICKING 상태의 출고만 패킹을 시작할 수 있습니다");
    }
    this.status = "PACKING";
    this.updatedBy = updatedBy;
  }

  public void ship(String carrier, String trackingNumber, Long shippedBy) {
    if (!"PACKING".equals(this.status)) {
      throw new IllegalStateException("PACKING 상태의 출고만 발송할 수 있습니다");
    }
    this.status = "SHIPPED";
    this.carrier = carrier;
    this.trackingNumber = trackingNumber;
    this.shippedAt = LocalDateTime.now();
    this.shippedBy = shippedBy;
    this.updatedBy = shippedBy;
  }

  public void deliver(String receivedBy, Long updatedBy) {
    if (!"SHIPPED".equals(this.status)) {
      throw new IllegalStateException("SHIPPED 상태의 출고만 배송 완료할 수 있습니다");
    }
    this.status = "DELIVERED";
    this.deliveredAt = LocalDateTime.now();
    this.receivedBy = receivedBy;
    this.updatedBy = updatedBy;
  }

  public void cancel(Long updatedBy) {
    if ("SHIPPED".equals(this.status) || "DELIVERED".equals(this.status)) {
      throw new IllegalStateException("발송 후에는 취소할 수 없습니다");
    }
    this.status = "CANCELLED";
    this.updatedBy = updatedBy;
  }
}
