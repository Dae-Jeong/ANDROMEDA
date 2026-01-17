package me.daejeong.andromeda.common.dto.product;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 제품 변경 이력 정보
 *
 * @param id 이력 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param categoryId 카테고리 ID
 * @param categoryName 카테고리 이름
 * @param description 제품 설명
 * @param manufacturer 제조사
 * @param origin 원산지
 * @param sku SKU
 * @param validFrom 유효 시작일
 * @param validTo 유효 종료일 (null이면 현재 유효)
 * @param changeReason 변경 사유
 * @param changedBy 변경자 ID
 * @param changedByName 변경자 이름
 */
@Builder
public record ProductHistoryInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    Long categoryId,
    String categoryName,
    String description,
    String manufacturer,
    String origin,
    String sku,
    LocalDateTime validFrom,
    LocalDateTime validTo,
    String changeReason,
    Long changedBy,
    String changedByName) {}
