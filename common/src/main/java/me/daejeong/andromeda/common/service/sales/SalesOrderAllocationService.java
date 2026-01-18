package me.daejeong.andromeda.common.service.sales;

import java.util.List;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/**
 * 판매 주문 LOT 할당 서비스
 *
 * <p>주문 품목에 대해 FIFO(유통기한 순) 방식으로 LOT를 할당하고 관리합니다.
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>재고 할당 (FIFO)
 *   <li>할당 해제
 *   <li>LOT 재할당
 *   <li>할당 내역 조회
 * </ul>
 *
 * <p>호출 시점:
 *
 * <ul>
 *   <li>allocateInventory: SalesOrderService.confirmSalesOrder() 내부
 *   <li>deallocateInventory: SalesOrderService.cancelSalesOrder() 내부
 * </ul>
 */
public interface SalesOrderAllocationService {

  // === 조회 ===

  /**
   * 주문별 LOT 할당 내역 조회
   *
   * @param salesOrderId 판매 주문 ID
   * @return LOT 할당 목록
   */
  List<SalesOrderAllocationInfo> getAllocationsBySalesOrder(Long salesOrderId);

  /**
   * 주문 품목별 LOT 할당 내역 조회
   *
   * @param salesOrderItemId 주문 품목 ID
   * @return LOT 할당 목록
   */
  List<SalesOrderAllocationInfo> getAllocationsBySalesOrderItem(Long salesOrderItemId);

  // === 할당/해제 ===

  /**
   * 재고 할당 (FIFO)
   *
   * <p>주문 품목에 대해 유통기한이 빠른 LOT부터 우선 할당합니다.
   *
   * <ul>
   *   <li>단일 LOT로 부족한 경우 복수 LOT에 분할 할당
   *   <li>내부적으로 InventoryService.reserveInventory() 호출
   *   <li>재고 부족 시 INSUFFICIENT 예외
   * </ul>
   *
   * @param salesOrderItemId 주문 품목 ID
   * @param context 서비스 컨텍스트
   * @return 할당된 LOT 목록
   */
  List<SalesOrderAllocationInfo> allocateInventory(Long salesOrderItemId, ServiceContext context);

  /**
   * 할당 해제
   *
   * <p>주문 품목의 모든 LOT 할당을 해제하고 가용재고를 복구합니다.
   *
   * <ul>
   *   <li>내부적으로 InventoryService.releaseReserve() 호출
   *   <li>피킹 완료된 할당은 해제 불가 (INVALID_TRANSITION 예외)
   * </ul>
   *
   * @param salesOrderItemId 주문 품목 ID
   * @param context 서비스 컨텍스트
   */
  void deallocateInventory(Long salesOrderItemId, ServiceContext context);

  // === 재할당 ===

  /**
   * LOT 재할당
   *
   * <p>재고 실사 후 불일치 발견 시 기존 할당을 해제하고 FIFO 순서로 재할당합니다.
   *
   * @param salesOrderItemId 주문 품목 ID
   * @param command 재할당 커맨드 (사유)
   * @param context 서비스 컨텍스트
   * @return 재할당된 LOT 할당 목록
   */
  List<SalesOrderAllocationInfo> reallocate(
      Long salesOrderItemId, ReallocateSalesOrderItemCommand command, ServiceContext context);
}
