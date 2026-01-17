package me.daejeong.andromeda.common.dto.outbound;

import lombok.Builder;

/**
 * 패킹 작업 생성 커맨드
 *
 * @param pickingTaskId 피킹 작업 ID
 * @param priority 우선순위
 * @param notes 비고
 */
@Builder
public record CreatePackingTaskCommand(Long pickingTaskId, Integer priority, String notes) {}
