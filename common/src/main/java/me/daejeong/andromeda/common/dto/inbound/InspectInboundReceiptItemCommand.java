package me.daejeong.andromeda.common.dto.inbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 품목 검수 커맨드
 *
 * @param inboundReceiptItemId 입고 품목 ID
 * @param acceptedQuantity 양품 수량
 * @param rejectedQuantity 불량 수량
 * @param manufactureDate 제조일
 * @param expirationDate 유통기한
 * @param lotNumber LOT 번호 (선택, 미입력 시 자동 생성)
 * @param locationId 입고 로케이션 ID
 * @param notes 검수 메모
 */
@Builder
public record InspectInboundReceiptItemCommand(
    Long inboundReceiptItemId,
    BigDecimal acceptedQuantity,
    BigDecimal rejectedQuantity,
    LocalDate manufactureDate,
    LocalDate expirationDate,
    String lotNumber,
    Long locationId,
    String notes) {}
