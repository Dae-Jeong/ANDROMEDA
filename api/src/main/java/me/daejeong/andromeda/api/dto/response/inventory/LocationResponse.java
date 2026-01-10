package me.daejeong.andromeda.api.dto.response.inventory;

import java.time.LocalDateTime;
import lombok.Builder;

/* 로케이션 응답 DTO */
@Builder
public record LocationResponse(
    /* 로케이션 ID */
    Long id,

    /* 창고 ID */
    Long warehouseId,

    /* 창고 이름 */
    String warehouseName,

    /* 로케이션 코드 */
    String code,

    /* 로케이션 이름 */
    String name,

    /* Zone */
    String zone,

    /* Aisle */
    String aisle,

    /* Rack */
    String rack,

    /* Level */
    String level,

    /* 로케이션 타입 */
    String locationType,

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
