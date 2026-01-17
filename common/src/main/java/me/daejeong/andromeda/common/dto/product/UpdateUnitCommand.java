package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 단위 수정 커맨드
 *
 * @param name 단위 이름
 * @param allowDecimal 소수점 허용 여부
 * @param description 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateUnitCommand(
    String name, Boolean allowDecimal, String description, Boolean active) {}
