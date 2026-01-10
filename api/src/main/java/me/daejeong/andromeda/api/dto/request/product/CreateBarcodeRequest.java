package me.daejeong.andromeda.api.dto.request.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/* 바코드 등록 요청 DTO */
@Builder
public record CreateBarcodeRequest(
    /* 바코드 값 (유일값) */
    @NotBlank(message = "바코드 값은 필수입니다") @Size(max = 100, message = "바코드는 100자를 초과할 수 없습니다")
        String barcode,

    /* 바코드 타입 (예: EAN13, CODE128, QR) */
    @NotBlank(message = "바코드 타입은 필수입니다") @Size(max = 20, message = "바코드 타입은 20자를 초과할 수 없습니다")
        String barcodeType,

    /* 주 바코드 여부 */
    @NotNull(message = "주 바코드 여부는 필수입니다") Boolean isPrimary,

    /* 바코드 설명 (선택) */
    @Size(max = 500, message = "바코드 설명은 500자를 초과할 수 없습니다") String description) {}
