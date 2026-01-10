package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 바코드 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateBarcodeRequest(
    /* 바코드 타입 */
    @Size(max = 20, message = "바코드 타입은 20자를 초과할 수 없습니다") String barcodeType,

    /* 주 바코드 여부 */
    Boolean isPrimary,

    /* 바코드 설명 */
    @Size(max = 500, message = "바코드 설명은 500자를 초과할 수 없습니다") String description,

    /* 활성 여부 */
    Boolean active) {}
