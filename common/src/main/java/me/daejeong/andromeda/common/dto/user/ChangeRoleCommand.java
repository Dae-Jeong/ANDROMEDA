package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 역할 변경 커맨드
 *
 * @param roleId 새 역할 ID
 */
@Builder
public record ChangeRoleCommand(Long roleId) {}
