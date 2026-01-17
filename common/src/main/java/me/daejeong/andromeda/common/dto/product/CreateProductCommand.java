package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 제품 생성 커맨드
 *
 * @param code 제품 코드 (유일값)
 * @param name 제품 이름
 * @param categoryId 카테고리 ID
 * @param baseUnitCode 기본 단위 코드 (예: EA, KG)
 * @param description 제품 설명
 * @param manufacturer 제조사
 * @param origin 원산지
 * @param sku SKU (Stock Keeping Unit)
 */
@Builder
public record CreateProductCommand(
    String code,
    String name,
    Long categoryId,
    String baseUnitCode,
    String description,
    String manufacturer,
    String origin,
    String sku) {}
