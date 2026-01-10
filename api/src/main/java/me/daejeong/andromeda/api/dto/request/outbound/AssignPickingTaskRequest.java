package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/**
 * 피커 할당 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>특정 피커에게 작업 할당
 *   <li>할당 후 상태: PENDING → ASSIGNED
 *   <li>피커 앱에서 작업 목록 확인 가능
 * </ul>
 */
@Builder
public record AssignPickingTaskRequest(
    /* 피커 ID (사용자 ID) */
    @NotNull(message = "피커 ID는 필수입니다") Long pickerId) {}
