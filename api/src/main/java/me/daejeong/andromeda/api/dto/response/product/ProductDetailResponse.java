package me.daejeong.andromeda.api.dto.response.product;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/* 제품 상세 응답 DTO */
@Builder
public record ProductDetailResponse(
    /* 제품 ID */
    Long id,

    /* 제품 코드 */
    String code,

    /* 제품 이름 */
    String name,

    /* 카테고리 정보 */
    CategoryResponse category,

    /* 기본 단위 코드 */
    String baseUnitCode,

    /* 기본 단위 이름 */
    String baseUnitName,

    /* 제품 설명 */
    String description,

    /* 제조사 */
    String manufacturer,

    /* 원산지 */
    String origin,

    /* SKU */
    String sku,

    /* 사용 가능 단위 목록 */
    List<ProductUnitResponse> units,

    /* 바코드 목록 */
    List<BarcodeResponse> barcodes,

    /* 활성 여부 */
    Boolean active,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
