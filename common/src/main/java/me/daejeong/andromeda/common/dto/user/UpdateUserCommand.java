package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 사용자 수정 커맨드
 *
 * @param name 사용자 이름
 * @param email 이메일
 * @param phone 전화번호
 * @param departmentId 부서 ID
 * @param active 활성 여부
 */
@Builder
public record UpdateUserCommand(
    String name, String email, String phone, Long departmentId, Boolean active) {}
