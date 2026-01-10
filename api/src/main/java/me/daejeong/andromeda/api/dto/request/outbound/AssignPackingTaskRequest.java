package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/** 패커 할당 요청 DTO */
@Builder
public record AssignPackingTaskRequest(
    /* 패커 ID (사용자 ID) */
    @NotNull(message = "패커 ID는 필수입니다") Long packerId) {}
