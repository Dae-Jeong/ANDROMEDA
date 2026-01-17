package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 출고 품목 정보
 *
 * @param id 품목 ID
 * @param salesOrderItemId 주문 품목 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param lotId LOT ID
 * @param lotNumber LOT 번호
 * @param quantity 출고 수량
 * @param unit 사용 단위
 * @param baseQuantity 기본 단위 환산 수량
 * @param notes 비고
 */
@Builder
public record OutboundShipmentItemInfo(
    Long id,
    Long salesOrderItemId,
    Long productId,
    String productCode,
    String productName,
    Long lotId,
    String lotNumber,
    BigDecimal quantity,
    String unit,
    BigDecimal baseQuantity,
    String notes) {}
