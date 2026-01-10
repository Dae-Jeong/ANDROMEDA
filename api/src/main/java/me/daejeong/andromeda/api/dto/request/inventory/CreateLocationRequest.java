package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 로케이션 생성 요청 DTO */
@Builder
public record CreateLocationRequest(
    /* 창고 ID */
    @NotNull(message = "창고 ID는 필수입니다") Long warehouseId,

    /* 로케이션 코드 (예: A-01-01) */
    @NotBlank(message = "로케이션 코드는 필수입니다") @Size(max = 50, message = "로케이션 코드는 50자를 초과할 수 없습니다")
        String code,

    /* 로케이션 이름 */
    @Size(max = 100, message = "로케이션 이름은 100자를 초과할 수 없습니다") String name,

    /* Zone (영역) */
    @Size(max = 20, message = "Zone은 20자를 초과할 수 없습니다") String zone,

    /* Aisle (통로) */
    @Size(max = 20, message = "Aisle은 20자를 초과할 수 없습니다") String aisle,

    /* Rack (선반) */
    @Size(max = 20, message = "Rack은 20자를 초과할 수 없습니다") String rack,

    /* Level (층) */
    @Size(max = 20, message = "Level은 20자를 초과할 수 없습니다") String level,

    /* 로케이션 타입 (STORAGE, PICKING, RECEIVING, SHIPPING) */
    @Size(max = 20, message = "타입은 20자를 초과할 수 없습니다") String locationType,

    /* 설명 */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description) {}
