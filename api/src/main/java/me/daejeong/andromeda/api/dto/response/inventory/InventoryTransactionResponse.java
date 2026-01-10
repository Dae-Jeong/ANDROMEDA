package me.daejeong.andromeda.api.dto.response.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/* 재고 거래 이력 응답 DTO */
@Builder
public record InventoryTransactionResponse(
    /* 거래 ID */
    Long id,

    /* 거래 타입 (INBOUND, OUTBOUND, ADJUST, MOVE, RESERVE, RELEASE) */
    String transactionType,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* LOT ID */
    Long lotId,

    /* LOT 번호 */
    String lotNumber,

    /* 로케이션 ID */
    Long locationId,

    /* 로케이션 코드 */
    String locationCode,

    /* 이동 대상 로케이션 ID (MOVE인 경우) */
    Long toLocationId,

    /* 이동 대상 로케이션 코드 */
    String toLocationCode,

    /* 거래 수량 */
    BigDecimal quantity,

    /* 거래 전 수량 */
    BigDecimal beforeQuantity,

    /* 거래 후 수량 */
    BigDecimal afterQuantity,

    /* 단위 */
    String unit,

    /* 참조 타입 (PURCHASE_ORDER, SALES_ORDER, INBOUND_RECEIPT 등) */
    String referenceType,

    /* 참조 ID */
    Long referenceId,

    /* 사유/메모 */
    String reason,

    /* 거래 일시 */
    LocalDateTime transactedAt,

    /* 거래자 ID */
    Long transactedBy,

    /* 거래자 이름 */
    String transactedByName) {}
