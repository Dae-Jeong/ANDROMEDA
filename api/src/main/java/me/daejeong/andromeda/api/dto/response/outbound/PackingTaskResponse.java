package me.daejeong.andromeda.api.dto.response.outbound;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 패킹 작업 응답 DTO
 *
 * <p>상태 흐름: PENDING → ASSIGNED → IN_PROGRESS → COMPLETED
 */
@Builder
public record PackingTaskResponse(
    /* 작업 ID */
    Long id,

    /* 작업 번호 (자동 생성, 예: PK-2024-00001) */
    String taskNumber,

    /* 피킹 작업 ID */
    Long pickingTaskId,

    /* 피킹 작업 번호 */
    String pickingTaskNumber,

    /* 판매 주문 ID */
    Long salesOrderId,

    /* 주문 번호 */
    String salesOrderNumber,

    /* 고객 이름 */
    String customerName,

    /* 작업 상태 */
    String status,

    /* 우선순위 */
    Integer priority,

    /* 패커 ID */
    Long packerId,

    /* 패커 이름 */
    String packerName,

    /* 포장 박스 수 */
    Integer boxCount,

    /* 총 중량 (kg) */
    BigDecimal totalWeight,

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
