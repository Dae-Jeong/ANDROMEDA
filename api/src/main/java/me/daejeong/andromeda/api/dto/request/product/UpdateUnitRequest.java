package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 단위 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateUnitRequest(
    /* 단위 이름 */
    @Size(max = 50, message = "단위 이름은 50자를 초과할 수 없습니다") String name,

    /* 소수점 허용 여부 */
    Boolean allowDecimal,

    /* 설명 */
    @Size(max = 500, message = "설명은 500자를 초과할 수 없습니다") String description,

    /* 활성 여부 */
    Boolean active) {}
