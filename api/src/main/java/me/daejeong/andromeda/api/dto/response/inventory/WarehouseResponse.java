package me.daejeong.andromeda.api.dto.response.inventory;

import java.time.LocalDateTime;
import lombok.Builder;

/* 창고 응답 DTO */
@Builder
public record WarehouseResponse(
    /* 창고 ID */
    Long id,

    /* 창고 코드 */
    String code,

    /* 창고 이름 */
    String name,

    /* 창고 주소 */
    String address,

    /* 창고 설명 */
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
