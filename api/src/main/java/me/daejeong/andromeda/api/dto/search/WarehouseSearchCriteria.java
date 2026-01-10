package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 창고 검색 조건 DTO
 *
 * <p>사용: GET /warehouses
 */
@Builder
public record WarehouseSearchCriteria(
    /* 창고 코드 (부분 일치) */
    String code,

    /* 창고 이름 (부분 일치) */
    String name,

    /* 주소 (부분 일치) */
    String address,

    /* 활성 여부 */
    Boolean active) {}
