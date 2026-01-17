package me.daejeong.andromeda.common.dto.inbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 품목 정보
 *
 * @param id 품목 ID
 * @param purchaseOrderItemId 발주 품목 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param receivedQuantity 수령 수량
 * @param unitSnapshot 사용 단위 스냅샷
 * @param conversionRateSnapshot 변환 비율 스냅샷
 * @param acceptedQuantity 양품 수량 (검수 후)
 * @param rejectedQuantity 불량 수량 (검수 후)
 * @param baseQuantity 기본 단위 환산 수량 (양품만, 재고 증가량)
 * @param lotId 생성된 LOT ID
 * @param lotNumber LOT 번호
 * @param manufactureDate 제조일
 * @param expirationDate 유통기한
 * @param locationId 입고 로케이션 ID
 * @param locationCode 로케이션 코드
 * @param notes 비고
 */
@Builder
public record InboundReceiptItemInfo(
    Long id,
    Long purchaseOrderItemId,
    Long productId,
    String productCode,
    String productName,
    BigDecimal receivedQuantity,
    String unitSnapshot,
    BigDecimal conversionRateSnapshot,
    BigDecimal acceptedQuantity,
    BigDecimal rejectedQuantity,
    BigDecimal baseQuantity,
    Long lotId,
    String lotNumber,
    LocalDate manufactureDate,
    LocalDate expirationDate,
    Long locationId,
    String locationCode,
    String notes) {}
