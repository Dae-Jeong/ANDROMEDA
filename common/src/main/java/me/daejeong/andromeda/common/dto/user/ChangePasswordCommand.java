package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 비밀번호 변경 커맨드
 *
 * @param currentPassword 현재 비밀번호
 * @param newPassword 새 비밀번호
 */
@Builder
public record ChangePasswordCommand(String currentPassword, String newPassword) {}
