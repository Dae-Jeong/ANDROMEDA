package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 로케이션 검색 조건 DTO
 *
 * <p>사용: GET /locations
 */
@Builder
public record LocationSearchCriteria(
    /* 창고 ID */
    Long warehouseId,

    /* 로케이션 코드 (부분 일치) */
    String code,

    /* 로케이션 이름 (부분 일치) */
    String name,

    /* 로케이션 유형 (RACK, SHELF, BIN, FLOOR 등) */
    String locationType,

    /* 존(Zone) */
    String zone,

    /* 활성 여부 */
    Boolean active) {}
