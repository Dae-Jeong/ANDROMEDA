package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 패킹 작업 생성 요청 DTO
 *
 * <p>흐름: 피킹 완료 → 패킹 작업 생성 → 할당 → 수행 → 완료
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>pickingTaskId: 피킹 완료된 작업 기준으로 패킹 태스크 생성
 *   <li>피킹된 물품을 포장하고 배송 준비
 * </ul>
 */
@Builder
public record CreatePackingTaskRequest(
    /* 피킹 작업 ID */
    @NotNull(message = "피킹 작업 ID는 필수입니다") Long pickingTaskId,

    /* 우선순위 */
    Integer priority,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
