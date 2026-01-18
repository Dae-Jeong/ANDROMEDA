package me.daejeong.andromeda.common.domain.outbound;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;

/** 출고 품목 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboundShipmentItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 출고 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "outbound_shipment_id", nullable = false)
  private OutboundShipment outboundShipment;

  /** 판매 주문 품목 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sales_order_item_id", nullable = false)
  private SalesOrderItem salesOrderItem;

  /** 제품 */
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  /** 출고 수량 (기본 단위) */
  @Column(nullable = false, precision = 18, scale = 4)
  private BigDecimal shippedQuantity;

  /** 비고 */
  @Column(columnDefinition = "TEXT")
  private String notes;

  @Builder
  public OutboundShipmentItem(
      OutboundShipment outboundShipment,
      SalesOrderItem salesOrderItem,
      Product product,
      BigDecimal shippedQuantity,
      String notes) {
    this.outboundShipment = outboundShipment;
    this.salesOrderItem = salesOrderItem;
    this.product = product;
    this.shippedQuantity = shippedQuantity;
    this.notes = notes;
  }

  /** 출고 품목 수정 */
  public void update(BigDecimal shippedQuantity, String notes) {
    this.shippedQuantity = shippedQuantity;
    this.notes = notes;
  }
}
