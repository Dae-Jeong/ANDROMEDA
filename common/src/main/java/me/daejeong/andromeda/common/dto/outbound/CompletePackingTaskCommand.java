package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import lombok.Builder;

/**
 * 패킹 완료 커맨드
 *
 * @param boxCount 포장 박스 수
 * @param totalWeight 총 중량 (kg)
 * @param completionNotes 완료 메모
 */
@Builder
public record CompletePackingTaskCommand(
    Integer boxCount, BigDecimal totalWeight, String completionNotes) {}
