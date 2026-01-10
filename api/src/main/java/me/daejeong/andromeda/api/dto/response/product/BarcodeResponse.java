package me.daejeong.andromeda.api.dto.response.product;

import java.time.LocalDateTime;
import lombok.Builder;

/* 바코드 응답 DTO */
@Builder
public record BarcodeResponse(
    /* 바코드 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 바코드 값 */
    String barcode,

    /* 바코드 타입 */
    String barcodeType,

    /* 주 바코드 여부 */
    Boolean isPrimary,

    /* 바코드 설명 */
    String description,

    /* 활성 여부 */
    Boolean active,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
