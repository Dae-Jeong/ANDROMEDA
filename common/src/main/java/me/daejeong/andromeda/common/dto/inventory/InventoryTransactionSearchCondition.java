package me.daejeong.andromeda.common.dto.inventory;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 재고 거래 이력 검색 조건
 *
 * @param transactionType 거래 타입
 * @param productId 제품 ID
 * @param lotId LOT ID
 * @param locationId 로케이션 ID
 * @param referenceType 참조 타입
 * @param referenceId 참조 ID
 * @param transactedBy 거래자 ID
 * @param fromDate 시작 일시
 * @param toDate 종료 일시
 */
@Builder
public record InventoryTransactionSearchCondition(
    String transactionType,
    Long productId,
    Long lotId,
    Long locationId,
    String referenceType,
    Long referenceId,
    Long transactedBy,
    LocalDateTime fromDate,
    LocalDateTime toDate) {}
