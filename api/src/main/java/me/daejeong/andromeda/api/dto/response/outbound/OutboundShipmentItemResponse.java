package me.daejeong.andromeda.api.dto.response.outbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 출고 품목 응답 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>복수 LOT 할당 시 품목이 분할되어 LOT별로 기록
 *   <li>allow_decimal=false 단위(BOX)는 EA로 분할
 *   <li>예: 주문 5 BOX → LOT1에서 70 EA, LOT2에서 30 EA 출고
 * </ul>
 */
@Builder
public record OutboundShipmentItemResponse(
    /* 품목 ID */
    Long id,

    /* 주문 품목 ID */
    Long salesOrderItemId,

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

    /* 출고 수량 */
    BigDecimal quantity,

    /* 사용 단위 */
    String unit,

    /* 기본 단위 환산 수량 */
    BigDecimal baseQuantity,

    /* 비고 */
    String notes) {}
