package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 로케이션 생성 커맨드
 *
 * @param warehouseId 창고 ID
 * @param code 로케이션 코드
 * @param name 로케이션 이름
 * @param zone Zone
 * @param aisle Aisle
 * @param rack Rack
 * @param level Level
 * @param locationType 로케이션 타입
 * @param description 설명
 */
@Builder
public record CreateLocationCommand(
    Long warehouseId,
    String code,
    String name,
    String zone,
    String aisle,
    String rack,
    String level,
    String locationType,
    String description) {}
