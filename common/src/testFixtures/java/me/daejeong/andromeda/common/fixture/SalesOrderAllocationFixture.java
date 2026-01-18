package me.daejeong.andromeda.common.fixture;

import java.math.BigDecimal;
import me.daejeong.andromeda.common.domain.inventory.Location;
import me.daejeong.andromeda.common.domain.inventory.Lot;
import me.daejeong.andromeda.common.domain.sales.SalesOrderAllocation;
import me.daejeong.andromeda.common.domain.sales.SalesOrderItem;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;

/** 판매 주문 LOT 할당 테스트 픽스처 */
public class SalesOrderAllocationFixture {

  /** 기본 판매 주문 할당 엔티티 생성 */
  public static SalesOrderAllocation salesOrderAllocation(
      SalesOrderItem salesOrderItem, Lot lot, Location location) {
    return SalesOrderAllocation.builder()
        .salesOrderItem(salesOrderItem)
        .lot(lot)
        .location(location)
        .allocatedQuantity(new BigDecimal("10"))
        .pickingOrder(1)
        .createdBy(1L)
        .build();
  }

  /** 커스텀 판매 주문 할당 생성 */
  public static SalesOrderAllocation salesOrderAllocation(
      SalesOrderItem salesOrderItem,
      Lot lot,
      Location location,
      BigDecimal allocatedQuantity,
      Integer pickingOrder) {
    return SalesOrderAllocation.builder()
        .salesOrderItem(salesOrderItem)
        .lot(lot)
        .location(location)
        .allocatedQuantity(allocatedQuantity)
        .pickingOrder(pickingOrder)
        .createdBy(1L)
        .build();
  }

  /** LOT 재할당 커맨드 */
  public static ReallocateSalesOrderItemCommand reallocateSalesOrderItemCommand() {
    return new ReallocateSalesOrderItemCommand("재고 실사 후 불일치 발견으로 재할당");
  }

  /** LOT 재할당 커맨드 (커스텀 사유) */
  public static ReallocateSalesOrderItemCommand reallocateSalesOrderItemCommand(String reason) {
    return new ReallocateSalesOrderItemCommand(reason);
  }
}
