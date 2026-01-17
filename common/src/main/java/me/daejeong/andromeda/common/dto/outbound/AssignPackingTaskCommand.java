package me.daejeong.andromeda.common.dto.outbound;

import lombok.Builder;

/**
 * 패킹 작업 할당 커맨드
 *
 * @param packerId 패커 ID (사용자 ID)
 */
@Builder
public record AssignPackingTaskCommand(Long packerId) {}
