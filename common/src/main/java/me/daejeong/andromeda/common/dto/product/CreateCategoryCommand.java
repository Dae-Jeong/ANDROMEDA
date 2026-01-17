package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 카테고리 생성 커맨드
 *
 * @param code 카테고리 코드
 * @param name 카테고리 이름
 * @param parentCategoryId 상위 카테고리 ID
 * @param description 설명
 */
@Builder
public record CreateCategoryCommand(
    String code, String name, Long parentCategoryId, String description) {}
