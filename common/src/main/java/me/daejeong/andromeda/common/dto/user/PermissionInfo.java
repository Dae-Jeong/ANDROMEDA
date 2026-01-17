package me.daejeong.andromeda.common.dto.user;

import lombok.Builder;

/**
 * 권한 정보
 *
 * @param code 권한 코드
 * @param name 권한 이름
 * @param description 권한 설명
 * @param category 권한 카테고리 (예: USER, PRODUCT, INVENTORY)
 */
@Builder
public record PermissionInfo(String code, String name, String description, String category) {}
