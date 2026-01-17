package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 사용자 검색 조건
 *
 * @param name 이름 (LIKE 검색)
 * @param email 이메일 (LIKE 검색)
 * @param loginId 로그인 ID (LIKE 검색)
 * @param departmentId 부서 ID
 * @param roleId 역할 ID
 * @param active 활성 여부
 */
@Builder
public record UserSearchCondition(
    String name, String email, String loginId, Long departmentId, Long roleId, Boolean active) {}
