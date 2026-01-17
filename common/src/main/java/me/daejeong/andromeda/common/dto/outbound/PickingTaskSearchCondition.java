package me.daejeong.andromeda.common.dto.outbound;

import lombok.Builder;

/**
 * 피킹 작업 검색 조건
 *
 * @param status 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED)
 * @param pickerId 피커 ID
 * @param salesOrderId 판매 주문 ID
 * @param maxPriority 우선순위 이하
 */
@Builder
public record PickingTaskSearchCondition(
    String status, Long pickerId, Long salesOrderId, Integer maxPriority) {}
