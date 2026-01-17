package me.daejeong.andromeda.common.dto.outbound;

import lombok.Builder;

/**
 * 피킹 작업 할당 커맨드
 *
 * @param pickerId 피커 ID (사용자 ID)
 */
@Builder
public record AssignPickingTaskCommand(Long pickerId) {}
