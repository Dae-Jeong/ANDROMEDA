package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 역할 생성 커맨드
 *
 * @param code 역할 코드
 * @param name 역할 이름
 * @param description 설명
 */
@Builder
public record CreateRoleCommand(String code, String name, String description) {}
