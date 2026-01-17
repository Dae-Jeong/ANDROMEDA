package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 창고 검색 조건
 *
 * @param code 창고 코드 (부분 일치)
 * @param name 창고 이름 (부분 일치)
 * @param address 주소 (부분 일치)
 * @param active 활성 여부
 */
@Builder
public record WarehouseSearchCondition(String code, String name, String address, Boolean active) {}
