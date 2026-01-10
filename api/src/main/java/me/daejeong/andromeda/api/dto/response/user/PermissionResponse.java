package me.daejeong.andromeda.api.dto.response.user;

import lombok.Builder;

/* 권한 응답 DTO */
@Builder
public record PermissionResponse(
    /* 권한 코드 */
    String code,

    /* 권한 이름 */
    String name,

    /* 권한 설명 */
    String description,

    /* 권한 카테고리 (예: USER, PRODUCT, INVENTORY) */
    String category) {}
