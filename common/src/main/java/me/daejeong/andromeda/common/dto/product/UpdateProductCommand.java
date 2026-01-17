package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 제품 수정 커맨드
 *
 * @param name 제품 이름
 * @param categoryId 카테고리 ID
 * @param description 제품 설명
 * @param manufacturer 제조사
 * @param origin 원산지
 * @param sku SKU
 * @param active 활성 여부
 */
@Builder
public record UpdateProductCommand(
    String name,
    Long categoryId,
    String description,
    String manufacturer,
    String origin,
    String sku,
    Boolean active) {}
