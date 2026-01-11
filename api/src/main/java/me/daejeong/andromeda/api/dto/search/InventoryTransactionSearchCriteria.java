package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 재고 거래 이력 검색 조건
 *
 * <p>조회 가능 필터:
 *
 * <ul>
 *   <li>transactionType: 거래 타입 (INBOUND, OUTBOUND, ADJUST, MOVE, RESERVE, RELEASE)
 *   <li>productId: 제품 ID
 *   <li>lotId: LOT ID
 *   <li>locationId: 로케이션 ID
 *   <li>referenceType: 참조 타입 (PURCHASE_ORDER, SALES_ORDER, INBOUND_RECEIPT 등)
 *   <li>referenceId: 참조 ID
 *   <li>transactedBy: 거래자 ID
 *   <li>fromDate: 시작 일시
 *   <li>toDate: 종료 일시
 * </ul>
 */
@Builder
public record InventoryTransactionSearchCriteria(
    /* 거래 타입 */
    String transactionType,

    /* 제품 ID */
    Long productId,

    /* LOT ID */
    Long lotId,

    /* 로케이션 ID */
    Long locationId,

    /* 참조 타입 */
    String referenceType,

    /* 참조 ID */
    Long referenceId,

    /* 거래자 ID */
    Long transactedBy,

    /* 시작 일시 */
    LocalDateTime fromDate,

    /* 종료 일시 */
    LocalDateTime toDate) {}
