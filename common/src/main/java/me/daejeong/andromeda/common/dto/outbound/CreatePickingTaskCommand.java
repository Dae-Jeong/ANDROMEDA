package me.daejeong.andromeda.common.dto.outbound;

import lombok.Builder;

/**
 * 피킹 작업 생성 커맨드
 *
 * @param salesOrderId 판매 주문 ID
 * @param priority 우선순위
 * @param notes 비고
 */
@Builder
public record CreatePickingTaskCommand(Long salesOrderId, Integer priority, String notes) {}
