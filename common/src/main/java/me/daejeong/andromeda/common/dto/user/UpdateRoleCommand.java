package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 역할 수정 커맨드
 *
 * @param name 역할 이름
 * @param description 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateRoleCommand(String name, String description, Boolean active) {}
