package me.daejeong.andromeda.common.service.sales;

import java.util.List;
import me.daejeong.andromeda.common.dto.sales.ReallocateSalesOrderItemCommand;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;
import me.daejeong.andromeda.common.support.ServiceContext;

/**
 * 판매 주문 LOT 할당 서비스
 *
 * <p>주문 확정 시 FIFO 순서로 자동 생성되는 LOT 할당 정보를 관리합니다.
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>주문별 LOT 할당 내역 조회
 *   <li>주문 품목별 LOT 할당 내역 조회
 *   <li>LOT 재할당 (재고 실사 불일치 시)
 * </ul>
 *
 * <p>생성 시점: 주문 확정(confirm) 시 SalesOrderService에서 자동 생성
 */
public interface SalesOrderAllocationService {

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
