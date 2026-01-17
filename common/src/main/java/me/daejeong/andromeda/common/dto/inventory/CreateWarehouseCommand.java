package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 창고 생성 커맨드
 *
 * @param code 창고 코드
 * @param name 창고 이름
 * @param address 창고 주소
 * @param description 창고 설명
 */
@Builder
public record CreateWarehouseCommand(
    String code, String name, String address, String description) {}
