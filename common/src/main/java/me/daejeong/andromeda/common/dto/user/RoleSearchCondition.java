package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 역할 검색 조건
 *
 * @param code 역할 코드 (부분 일치)
 * @param name 역할 이름 (부분 일치)
 * @param active 활성 여부
 */
@Builder
public record RoleSearchCondition(String code, String name, Boolean active) {}
