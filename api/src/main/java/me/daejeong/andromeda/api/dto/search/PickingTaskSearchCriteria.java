package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/** 피킹 작업 검색 조건 DTO */
@Builder
public record PickingTaskSearchCriteria(
    /* 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED) */
    String status,

    /* 피커 ID */
    Long pickerId,

    /* 판매 주문 ID */
    Long salesOrderId,

    /* 우선순위 이하 (1이면 최우선만) */
    Integer maxPriority) {}
