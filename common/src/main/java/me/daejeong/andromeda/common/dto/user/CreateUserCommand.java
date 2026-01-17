package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 사용자 생성 커맨드
 *
 * @param loginId 로그인 ID
 * @param password 비밀번호
 * @param name 사용자 이름
 * @param email 이메일
 * @param phone 전화번호
 * @param departmentId 부서 ID
 * @param roleId 역할 ID
 */
@Builder
public record CreateUserCommand(
    String loginId,
    String password,
    String name,
    String email,
    String phone,
    Long departmentId,
    Long roleId) {}
