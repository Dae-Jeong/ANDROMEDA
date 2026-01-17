package me.daejeong.andromeda.api.controller.inventory;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inventory.InventoryTransactionDocs;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventoryTransactionSearchCriteria;
import me.daejeong.andromeda.api.mapper.inventory.InventoryMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inventory.InventoryTransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 재고 거래 이력 API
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
@RestController
@RequestMapping("/api/v1/inventory-transactions")
@RequiredArgsConstructor
public class InventoryTransactionController {

  private final InventoryTransactionService inventoryTransactionService;
  private final InventoryMapper inventoryMapper;

  /**
   * 재고 거래 이력 목록 조회
   *
   * @param criteria 검색 조건 (transactionType, productId, lotId, locationId, referenceType 등)
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 거래 이력 목록
   */
  @ApiDocs(InventoryTransactionDocs.GetTransactions.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<InventoryTransactionResponse>>> getTransactions(
      @ModelAttribute InventoryTransactionSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result =
        inventoryTransactionService.getTransactions(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryTransactionResponseList(result));
  }

  /**
   * 거래 상세 조회
   *
   * @param transactionId 거래 ID
   * @param context 요청 컨텍스트
   * @return 거래 상세 정보
   */
  @ApiDocs(InventoryTransactionDocs.GetTransaction.class)
  @GetMapping("/{transactionId}")
  public ResponseEntity<ApiBody<InventoryTransactionResponse>> getTransaction(
      @PathVariable Long transactionId, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryTransactionService.getTransaction(transactionId, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /**
   * 참조 문서별 거래 조회
   *
   * @param referenceType 참조 타입 (PURCHASE_ORDER, SALES_ORDER, INBOUND_RECEIPT 등)
   * @param referenceId 참조 ID
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 거래 이력 목록
   */
  @ApiDocs(InventoryTransactionDocs.GetTransactionsByReference.class)
  @GetMapping("/by-reference")
  public ResponseEntity<ApiBody<List<InventoryTransactionResponse>>> getTransactionsByReference(
      @RequestParam String referenceType,
      @RequestParam Long referenceId,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result =
        inventoryTransactionService.getTransactionsByReference(
            referenceType, referenceId, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryTransactionResponseList(result));
  }

  /**
   * 제품별 거래 이력 조회
   *
   * @param productId 제품 ID
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 거래 이력 목록
   */
  @ApiDocs(InventoryTransactionDocs.GetTransactionsByProduct.class)
  @GetMapping("/by-product/{productId}")
  public ResponseEntity<ApiBody<List<InventoryTransactionResponse>>> getTransactionsByProduct(
      @PathVariable Long productId,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result =
        inventoryTransactionService.getTransactionsByProduct(
            productId, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryTransactionResponseList(result));
  }

  /**
   * LOT별 거래 이력 조회
   *
   * @param lotId LOT ID
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 거래 이력 목록
   */
  @ApiDocs(InventoryTransactionDocs.GetTransactionsByLot.class)
  @GetMapping("/by-lot/{lotId}")
  public ResponseEntity<ApiBody<List<InventoryTransactionResponse>>> getTransactionsByLot(
      @PathVariable Long lotId,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result =
        inventoryTransactionService.getTransactionsByLot(lotId, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryTransactionResponseList(result));
  }

  /**
   * 로케이션별 거래 이력 조회
   *
   * @param locationId 로케이션 ID
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 거래 이력 목록
   */
  @ApiDocs(InventoryTransactionDocs.GetTransactionsByLocation.class)
  @GetMapping("/by-location/{locationId}")
  public ResponseEntity<ApiBody<List<InventoryTransactionResponse>>> getTransactionsByLocation(
      @PathVariable Long locationId,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result =
        inventoryTransactionService.getTransactionsByLocation(
            locationId, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryTransactionResponseList(result));
  }
}
