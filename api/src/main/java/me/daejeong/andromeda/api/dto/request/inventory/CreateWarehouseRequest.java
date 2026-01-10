package me.daejeong.andromeda.api.dto.request.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 창고 생성 요청 DTO */
@Builder
public record CreateWarehouseRequest(
    /* 창고 코드 */
    @NotBlank(message = "창고 코드는 필수입니다") @Size(max = 50, message = "창고 코드는 50자를 초과할 수 없습니다")
        String code,

    /* 창고 이름 */
    @NotBlank(message = "창고 이름은 필수입니다") @Size(max = 100, message = "창고 이름은 100자를 초과할 수 없습니다")
        String name,

    /* 창고 주소 */
    @Size(max = 500, message = "주소는 500자를 초과할 수 없습니다") String address,

    /* 창고 설명 */
    @Size(max = 1000, message = "설명은 1000자를 초과할 수 없습니다") String description) {}
