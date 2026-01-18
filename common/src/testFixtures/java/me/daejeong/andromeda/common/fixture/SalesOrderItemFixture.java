package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.domain.product.Product;
import me.daejeong.andromeda.common.domain.sales.SalesOrder;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import me.daejeong.andromeda.common.dto.sales.CreateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.UpdateSalesOrderItemCommand;

/** 판매 주문 품목 테스트 픽스처 */
public class SalesOrderItemFixture {

  /** 기본 판매 주문 품목 엔티티 생성 */
  public static SalesOrderItem salesOrderItem(SalesOrder salesOrder, Product product) {
    return SalesOrderItem.builder()
        .salesOrder(salesOrder)
        .product(product)
        .quantity(new BigDecimal("10"))
        .unitSnapshot("EA")
        .conversionRateSnapshot(BigDecimal.ONE)
        .unitPrice(new BigDecimal("1000"))
        .notes("테스트 품목")
        .build();
  }

  /** 커스텀 판매 주문 품목 생성 */
  public static SalesOrderItem salesOrderItem(
      SalesOrder salesOrder,
      Product product,
      BigDecimal quantity,
      String unitSnapshot,
      BigDecimal conversionRate,
      BigDecimal unitPrice) {
    return SalesOrderItem.builder()
        .salesOrder(salesOrder)
        .product(product)
        .quantity(quantity)
        .unitSnapshot(unitSnapshot)
        .conversionRateSnapshot(conversionRate)
        .unitPrice(unitPrice)
        .build();
  }

  /** 판매 주문 품목 생성 커맨드 */
  public static CreateSalesOrderItemCommand createSalesOrderItemCommand(Long productId) {
    return CreateSalesOrderItemCommand.builder()
        .productId(productId)
        .quantity(new BigDecimal("10"))
        .unit("EA")
        .unitPrice(new BigDecimal("1000"))
        .notes("신규 품목")
        .build();
  }

  /** 판매 주문 품목 생성 커맨드 (커스텀) */
  public static CreateSalesOrderItemCommand createSalesOrderItemCommand(
      Long productId, BigDecimal quantity, String unit, BigDecimal unitPrice) {
    return CreateSalesOrderItemCommand.builder()
        .productId(productId)
        .quantity(quantity)
        .unit(unit)
        .unitPrice(unitPrice)
        .build();
  }

  /** 판매 주문 품목 수정 커맨드 */
  public static UpdateSalesOrderItemCommand updateSalesOrderItemCommand() {
    return UpdateSalesOrderItemCommand.builder()
        .quantity(new BigDecimal("20"))
        .unit("EA")
        .unitPrice(new BigDecimal("1500"))
        .notes("수정된 품목")
        .build();
  }

  /** 판매 주문 품목 수정 커맨드 (커스텀) */
  public static UpdateSalesOrderItemCommand updateSalesOrderItemCommand(
      BigDecimal quantity, String unit, BigDecimal unitPrice) {
    return UpdateSalesOrderItemCommand.builder()
        .quantity(quantity)
        .unit(unit)
        .unitPrice(unitPrice)
        .build();
  }
}
