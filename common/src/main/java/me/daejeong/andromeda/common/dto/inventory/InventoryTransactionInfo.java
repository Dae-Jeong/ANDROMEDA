package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 재고 거래 이력 정보
 *
 * @param id 거래 ID
 * @param transactionType 거래 타입 (INBOUND, OUTBOUND, ADJUST, MOVE, RESERVE, RELEASE)
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param lotId LOT ID
 * @param lotNumber LOT 번호
 * @param locationId 로케이션 ID
 * @param locationCode 로케이션 코드
 * @param toLocationId 이동 대상 로케이션 ID
 * @param toLocationCode 이동 대상 로케이션 코드
 * @param quantity 거래 수량
 * @param beforeQuantity 거래 전 수량
 * @param afterQuantity 거래 후 수량
 * @param unit 단위
 * @param referenceType 참조 타입
 * @param referenceId 참조 ID
 * @param reason 사유
 * @param transactedAt 거래 일시
 * @param transactedBy 거래자 ID
 * @param transactedByName 거래자 이름
 */
@Builder
public record InventoryTransactionInfo(
    Long id,
    String transactionType,
    Long productId,
    String productCode,
    String productName,
    Long lotId,
    String lotNumber,
    Long locationId,
    String locationCode,
    Long toLocationId,
    String toLocationCode,
    BigDecimal quantity,
    BigDecimal beforeQuantity,
    BigDecimal afterQuantity,
    String unit,
    String referenceType,
    Long referenceId,
    String reason,
    LocalDateTime transactedAt,
    Long transactedBy,
    String transactedByName) {}
