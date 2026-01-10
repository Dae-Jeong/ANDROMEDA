package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import me.daejeong.andromeda.common.validation.annotation.ValidUnitCode;

/* 단위 생성 요청 DTO */
@Builder
public record CreateUnitRequest(
    /* 단위 코드 (유일값, 예: EA, BOX, KG) */
    @NotBlank(message = "단위 코드는 필수입니다") @ValidUnitCode String code,

    /* 단위 이름 (예: 개, 박스, 킬로그램) */
    @NotBlank(message = "단위 이름은 필수입니다") @Size(max = 50, message = "단위 이름은 50자를 초과할 수 없습니다")
        String name,

    /* 소수점 허용 여부 (true: LITER, KG 등, false: BOX, PALLET 등) */
    @NotNull(message = "소수점 허용 여부는 필수입니다") Boolean allowDecimal,

    /* 설명 (선택) */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description) {}
