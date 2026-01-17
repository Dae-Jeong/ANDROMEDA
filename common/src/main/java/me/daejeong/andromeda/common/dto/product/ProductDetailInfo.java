package me.daejeong.andromeda.common.dto.product;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 제품 상세 정보
 *
 * @param id 제품 ID
 * @param code 제품 코드
 * @param name 제품 이름
 * @param category 카테고리 정보
 * @param baseUnitCode 기본 단위 코드
 * @param baseUnitName 기본 단위 이름
 * @param description 제품 설명
 * @param manufacturer 제조사
 * @param origin 원산지
 * @param sku SKU
 * @param units 사용 가능 단위 목록
 * @param barcodes 바코드 목록
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record ProductDetailInfo(
    Long id,
    String code,
    String name,
    CategoryInfo category,
    String baseUnitCode,
    String baseUnitName,
    String description,
    String manufacturer,
    String origin,
    String sku,
    List<ProductUnitInfo> units,
    List<BarcodeInfo> barcodes,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
