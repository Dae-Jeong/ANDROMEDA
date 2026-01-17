package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 창고 수정 커맨드
 *
 * @param code 창고 코드
 * @param name 창고 이름
 * @param address 창고 주소
 * @param description 창고 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateWarehouseCommand(
    String code, String name, String address, String description, Boolean active) {}
