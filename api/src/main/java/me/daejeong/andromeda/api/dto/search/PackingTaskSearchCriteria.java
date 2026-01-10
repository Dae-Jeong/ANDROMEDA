package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 패킹 작업 검색 조건 DTO
 *
 * <p>사용: GET /packing-tasks
 */
@Builder
public record PackingTaskSearchCriteria(
    /* 주문 ID */
    Long salesOrderId,

    /* 주문 번호 (부분 일치) */
    String orderNumber,

    /* 피킹 작업 ID */
    Long pickingTaskId,

    /* 작업 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED) */
    String status,

    /* 패커 ID */
    Long packerId,

    /* 할당 시작일 */
    LocalDate assignedDateFrom,

    /* 할당 종료일 */
    LocalDate assignedDateTo,

    /* 완료 시작일 */
    LocalDate completedDateFrom,

    /* 완료 종료일 */
    LocalDate completedDateTo,

    /* 우선순위 (HIGH, MEDIUM, LOW) */
    String priority) {}
