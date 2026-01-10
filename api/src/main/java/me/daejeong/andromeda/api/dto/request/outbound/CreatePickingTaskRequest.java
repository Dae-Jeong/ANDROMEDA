package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 피킹 작업 생성 요청 DTO
 *
 * <p>흐름: 판매 주문 CONFIRMED → 피킹 작업 생성 → 할당 → 수행 → 완료
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>salesOrderId: 확정된 주문 기준으로 피킹 태스크 생성
 *   <li>LOT 할당 정보(SalesOrderAllocation)를 기반으로 피킹 리스트 자동 생성
 *   <li>FIFO 순서대로 피킹해야 할 LOT/로케이션 정보 제공
 * </ul>
 */
@Builder
public record CreatePickingTaskRequest(
    /* 판매 주문 ID */
    @NotNull(message = "판매 주문 ID는 필수입니다") Long salesOrderId,

    /* 우선순위 (1: 최우선, 숫자가 클수록 낮은 우선순위) */
    Integer priority,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
