package me.daejeong.andromeda.common.dto.outbound;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 출고 완료 커맨드
 *
 * @param deliveredAt 배송 완료 시각
 * @param receivedBy 수령인
 * @param completionNotes 완료 메모
 */
@Builder
public record CompleteOutboundCommand(
    LocalDateTime deliveredAt, String receivedBy, String completionNotes) {}
