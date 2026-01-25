package me.daejeong.andromeda.common.dto.outbound;

import lombok.Builder;

/**
 * 출고 발송 커맨드
 *
 * @param carrier 운송사
 * @param trackingNumber 송장 번호
 * @param shipmentNotes 출고 메모
 */
@Builder
public record ShipOutboundCommand(String carrier, String trackingNumber, String shipmentNotes) {}
