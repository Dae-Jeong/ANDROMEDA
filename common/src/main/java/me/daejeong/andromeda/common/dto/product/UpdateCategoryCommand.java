package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 카테고리 수정 커맨드
 *
 * @param name 카테고리 이름
 * @param parentCategoryId 상위 카테고리 ID
 * @param description 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateCategoryCommand(
    String name, Long parentCategoryId, String description, Boolean active) {}
