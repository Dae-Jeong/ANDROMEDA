package me.daejeong.andromeda.common.dto.inventory;

import lombok.Builder;

/**
 * 로케이션 수정 커맨드
 *
 * @param code 로케이션 코드
 * @param name 로케이션 이름
 * @param zone Zone
 * @param aisle Aisle
 * @param rack Rack
 * @param level Level
 * @param locationType 로케이션 타입
 * @param description 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateLocationCommand(
    String code,
    String name,
    String zone,
    String aisle,
    String rack,
    String level,
    String locationType,
    String description,
    Boolean active) {}
