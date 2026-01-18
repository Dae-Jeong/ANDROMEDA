package me.daejeong.andromeda.common.domain.inbound;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.purchase.PurchaseOrderItem;

/** 입고 품목 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InboundReceiptItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 입고 접수 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "inbound_receipt_id", nullable = false)
  private InboundReceipt inboundReceipt;

  /** 발주 품목 (선택적) */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "purchase_order_item_id")
  private PurchaseOrderItem purchaseOrderItem;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 수령 수량 (사용 단위 기준) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal receivedQuantity;

  /** 사용 단위 스냅샷 */
  @Column(nullable = false)
  private String unitSnapshot;

  /** 변환 비율 스냅샷 */
  @Column(nullable = false, precision = 18, scale = 6)
  private BigDecimal conversionRateSnapshot;

  /** 양품 수량 (검수 후, 기본 단위) */
  @Column(precision = 18, scale = 4)
  private BigDecimal acceptedQuantity;

  /** 불량 수량 (검수 후, 기본 단위) */
  @Column(precision = 18, scale = 4)
  private BigDecimal rejectedQuantity;

  /** 기본 단위 환산 수량 (양품만, 재고 증가량) */
  @Column(precision = 18, scale = 4)
  private BigDecimal baseQuantity;

  /** 생성된 LOT */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "lot_id")
  private Lot lot;

  /** LOT 번호 (입력값) */
  private String lotNumber;

  /** 제조일 */
  private LocalDate manufactureDate;

  /** 유통기한 */
  private LocalDate expirationDate;

  /** 입고 로케이션 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id")
  private Location location;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  @Builder
  public InboundReceiptItem(
      InboundReceipt inboundReceipt,
      PurchaseOrderItem purchaseOrderItem,
      Product product,
      BigDecimal receivedQuantity,
      String unitSnapshot,
      BigDecimal conversionRateSnapshot,
      String lotNumber,
      LocalDate manufactureDate,
      LocalDate expirationDate,
      Location location,
      String notes) {
    this.inboundReceipt = inboundReceipt;
    this.purchaseOrderItem = purchaseOrderItem;
    this.product = product;
    this.receivedQuantity = receivedQuantity;
    this.unitSnapshot = unitSnapshot;
    this.conversionRateSnapshot = conversionRateSnapshot;
    this.lotNumber = lotNumber;
    this.manufactureDate = manufactureDate;
    this.expirationDate = expirationDate;
    this.location = location;
    this.notes = notes;
  }

  /** 검수 완료 */
  public void inspect(BigDecimal acceptedQuantity, BigDecimal rejectedQuantity) {
    BigDecimal totalBase = receivedQuantity.multiply(conversionRateSnapshot);
    BigDecimal inspectedTotal = acceptedQuantity.add(rejectedQuantity);

    if (inspectedTotal.compareTo(totalBase) != 0) {
      throw new IllegalStateException("양품 + 불량 수량이 수령 수량과 일치해야 합니다");
    }

    this.acceptedQuantity = acceptedQuantity;
    this.rejectedQuantity = rejectedQuantity;
    this.baseQuantity = acceptedQuantity; // 양품만 재고로 반영
  }

  /** LOT 연결 */
  public void linkLot(Lot lot) {
    this.lot = lot;
  }

  /** 품목 수정 */
  public void update(
      BigDecimal receivedQuantity,
      String unitSnapshot,
      BigDecimal conversionRateSnapshot,
      String lotNumber,
      LocalDate manufactureDate,
      LocalDate expirationDate,
      Location location,
      String notes) {
    this.receivedQuantity = receivedQuantity;
    this.unitSnapshot = unitSnapshot;
    this.conversionRateSnapshot = conversionRateSnapshot;
    this.lotNumber = lotNumber;
    this.manufactureDate = manufactureDate;
    this.expirationDate = expirationDate;
    this.location = location;
    this.notes = notes;
  }
}
