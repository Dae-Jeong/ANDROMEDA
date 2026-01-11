package me.daejeong.andromeda.api.service.inventory;

import java.util.List;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventoryTransactionSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/**
 * 재고 거래 이력 서비스
 *
 * <p>재고 변동 이력을 조회하는 기능을 제공합니다.
 *
 * <p>주요 기능:
 *
 * <ul>
 *   <li>거래 이력 목록 조회 (필터, 페이지네이션)
 *   <li>거래 상세 조회
 *   <li>참조 문서별 거래 조회
 *   <li>제품별 거래 이력
 *   <li>LOT별 거래 이력
 *   <li>로케이션별 거래 이력
 * </ul>
 */
public interface InventoryTransactionService {

  /** 재고 거래 이력 목록 조회 */
  List<InventoryTransactionResponse> getTransactions(
      InventoryTransactionSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 거래 상세 조회 */
  InventoryTransactionResponse getTransaction(Long transactionId, RequestContext context);

  /** 참조 문서별 거래 조회 */
  List<InventoryTransactionResponse> getTransactionsByReference(
      String referenceType, Long referenceId, CursorPageRequest page, RequestContext context);

  /** 제품별 거래 이력 조회 */
  List<InventoryTransactionResponse> getTransactionsByProduct(
      Long productId, CursorPageRequest page, RequestContext context);

  /** LOT별 거래 이력 조회 */
  List<InventoryTransactionResponse> getTransactionsByLot(
      Long lotId, CursorPageRequest page, RequestContext context);

  /** 로케이션별 거래 이력 조회 */
  List<InventoryTransactionResponse> getTransactionsByLocation(
      Long locationId, CursorPageRequest page, RequestContext context);
}
