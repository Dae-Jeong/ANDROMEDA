package me.daejeong.andromeda.api.dto.response.product;

import java.time.LocalDateTime;
import lombok.Builder;

/* 단위 응답 DTO */
@Builder
public record UnitResponse(
    /* 단위 코드 */
    String code,

    /* 단위 이름 */
    String name,

    /* 소수점 허용 여부 */
    Boolean allowDecimal,

    /* 설명 */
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
