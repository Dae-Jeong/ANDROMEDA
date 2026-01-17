package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 로그인 커맨드
 *
 * @param loginId 로그인 ID
 * @param password 비밀번호
 * @param forceLogout 기존 세션 강제 종료 여부
 */
@Builder
public record LoginCommand(String loginId, String password, Boolean forceLogout) {}
