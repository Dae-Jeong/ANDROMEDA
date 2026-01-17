package me.daejeong.andromeda.common.dto.outbound;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 패킹 작업 검색 조건
 *
 * @param salesOrderId 주문 ID
 * @param orderNumber 주문 번호 (부분 일치)
 * @param pickingTaskId 피킹 작업 ID
 * @param status 작업 상태
 * @param packerId 패커 ID
 * @param assignedDateFrom 할당 시작일
 * @param assignedDateTo 할당 종료일
 * @param completedDateFrom 완료 시작일
 * @param completedDateTo 완료 종료일
 * @param priority 우선순위
 */
@Builder
public record PackingTaskSearchCondition(
    Long salesOrderId,
    String orderNumber,
    Long pickingTaskId,
    String status,
    Long packerId,
    LocalDate assignedDateFrom,
    LocalDate assignedDateTo,
    LocalDate completedDateFrom,
    LocalDate completedDateTo,
    String priority) {}
