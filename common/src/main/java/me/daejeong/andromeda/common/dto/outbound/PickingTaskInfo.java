package me.daejeong.andromeda.common.dto.outbound;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import me.daejeong.andromeda.common.dto.sales.SalesOrderAllocationInfo;

/**
 * 피킹 작업 정보
 *
 * @param id 작업 ID
 * @param taskNumber 작업 번호
 * @param salesOrderId 판매 주문 ID
 * @param salesOrderNumber 주문 번호
 * @param customerName 고객 이름
 * @param status 작업 상태
 * @param priority 우선순위
 * @param pickerId 피커 ID
 * @param pickerName 피커 이름
 * @param pickingList 피킹할 LOT 목록
 * @param notes 비고
 * @param assignedAt 할당일시
 * @param startedAt 시작일시
 * @param completedAt 완료일시
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 */
@Builder
public record PickingTaskInfo(
    Long id,
    String taskNumber,
    Long salesOrderId,
    String salesOrderNumber,
    String customerName,
    String status,
    Integer priority,
    Long pickerId,
    String pickerName,
    List<SalesOrderAllocationInfo> pickingList,
    String notes,
    LocalDateTime assignedAt,
    LocalDateTime startedAt,
    LocalDateTime completedAt,
    LocalDateTime createdAt,
    Long createdBy) {}
