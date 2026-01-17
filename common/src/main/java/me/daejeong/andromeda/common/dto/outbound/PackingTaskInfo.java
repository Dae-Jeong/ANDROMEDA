package me.daejeong.andromeda.common.dto.outbound;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 패킹 작업 정보
 *
 * @param id 작업 ID
 * @param taskNumber 작업 번호
 * @param pickingTaskId 피킹 작업 ID
 * @param pickingTaskNumber 피킹 작업 번호
 * @param salesOrderId 판매 주문 ID
 * @param salesOrderNumber 주문 번호
 * @param customerName 고객 이름
 * @param status 작업 상태
 * @param priority 우선순위
 * @param packerId 패커 ID
 * @param packerName 패커 이름
 * @param boxCount 포장 박스 수
 * @param totalWeight 총 중량
 * @param notes 비고
 * @param assignedAt 할당일시
 * @param startedAt 시작일시
 * @param completedAt 완료일시
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 */
@Builder
public record PackingTaskInfo(
    Long id,
    String taskNumber,
    Long pickingTaskId,
    String pickingTaskNumber,
    Long salesOrderId,
    String salesOrderNumber,
    String customerName,
    String status,
    Integer priority,
    Long packerId,
    String packerName,
    Integer boxCount,
    BigDecimal totalWeight,
    String notes,
    LocalDateTime assignedAt,
    LocalDateTime startedAt,
    LocalDateTime completedAt,
    LocalDateTime createdAt,
    Long createdBy) {}
