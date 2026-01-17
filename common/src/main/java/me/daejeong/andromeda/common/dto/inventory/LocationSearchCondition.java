package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 로케이션 검색 조건
 *
 * @param warehouseId 창고 ID
 * @param code 로케이션 코드 (부분 일치)
 * @param name 로케이션 이름 (부분 일치)
 * @param locationType 로케이션 유형
 * @param zone Zone
 * @param active 활성 여부
 */
@Builder
public record LocationSearchCondition(
    Long warehouseId, String code, String name, String locationType, String zone, Boolean active) {}
