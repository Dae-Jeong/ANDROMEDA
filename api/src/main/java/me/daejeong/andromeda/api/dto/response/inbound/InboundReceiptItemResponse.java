package me.daejeong.andromeda.api.dto.response.inbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 품목 응답 DTO
 *
 * <p>단위 변환 & 검수 결과:
 *
 * <ul>
 *   <li>receivedQuantity: 수령 수량
 *   <li>acceptedQuantity: 양품 수량 (검수 후)
 *   <li>rejectedQuantity: 불량 수량 (검수 후)
 *   <li>baseQuantity: 양품의 기본 단위 환산 수량 (재고 증가량)
 * </ul>
 */
@Builder
public record InboundReceiptItemResponse(
    /* 품목 ID */
    Long id,

    /* 발주 품목 ID */
    Long purchaseOrderItemId,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 수령 수량 */
    BigDecimal receivedQuantity,

    /* 사용 단위 스냅샷 */
    String unitSnapshot,

    /* 변환 비율 스냅샷 */
    BigDecimal conversionRateSnapshot,

    /* 양품 수량 (검수 후) */
    BigDecimal acceptedQuantity,

    /* 불량 수량 (검수 후) */
    BigDecimal rejectedQuantity,

    /* 기본 단위 환산 수량 (양품만, 재고 증가량) */
    BigDecimal baseQuantity,

    /* 생성된 LOT ID */
    Long lotId,

    /* LOT 번호 */
    String lotNumber,

    /* 제조일 */
    LocalDate manufactureDate,

    /* 유통기한 */
    LocalDate expirationDate,

    /* 입고 로케이션 ID */
    Long locationId,

    /* 로케이션 코드 */
    String locationCode,

    /* 비고 */
    String notes) {}
