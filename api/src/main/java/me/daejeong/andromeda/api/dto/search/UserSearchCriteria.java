package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/**
 * 사용자 검색 조건 DTO
 *
 * <p>사용: GET /api/v1/users?name=홍&email=test&departmentId=1&roleId=1&active=true
 */
@Builder
public record UserSearchCriteria(
    /* 이름 (LIKE 검색) */
    String name,

    /* 이메일 (LIKE 검색) */
    String email,

    /* 로그인 ID (LIKE 검색) */
    String loginId,

    /* 부서 ID */
    Long departmentId,

    /* 역할 ID */
    Long roleId,

    /* 활성 여부 */
    Boolean active) {}
