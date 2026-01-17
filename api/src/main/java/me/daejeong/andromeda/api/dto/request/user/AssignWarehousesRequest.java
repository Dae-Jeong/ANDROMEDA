package me.daejeong.andromeda.api.dto.request.user;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Builder;

/* 사용자 창고 할당 요청 DTO */
@Builder
public record AssignWarehousesRequest(
    /* 할당할 창고 ID 목록 */
    @NotNull(message = "창고 ID 목록은 필수입니다") List<Long> warehouseIds) {}
