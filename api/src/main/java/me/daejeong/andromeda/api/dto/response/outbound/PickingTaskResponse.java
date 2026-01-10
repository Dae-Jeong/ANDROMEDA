package me.daejeong.andromeda.api.dto.response.outbound;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import me.daejeong.andromeda.api.dto.response.sales.SalesOrderAllocationResponse;

/**
 * 피킹 작업 응답 DTO
 *
 * <p>상태 흐름: PENDING → ASSIGNED → IN_PROGRESS → COMPLETED
 */
@Builder
public record PickingTaskResponse(
    /* 작업 ID */
    Long id,

    /* 작업 번호 (자동 생성, 예: PT-2024-00001) */
    String taskNumber,

    /* 판매 주문 ID */
    Long salesOrderId,

    /* 주문 번호 */
    String salesOrderNumber,

    /* 고객 이름 */
    String customerName,

    /* 작업 상태 (PENDING, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED) */
    String status,

    /* 우선순위 */
    Integer priority,

    /* 피커 ID */
    Long pickerId,

    /* 피커 이름 */
    String pickerName,

    /* 피킹할 LOT 목록 (FIFO 순서) */
    List<SalesOrderAllocationResponse> pickingList,

    /* 비고 */
    String notes,

    /* 할당일시 */
    LocalDateTime assignedAt,

    /* 시작일시 */
    LocalDateTime startedAt,

    /* 완료일시 */
    LocalDateTime completedAt,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy) {}
