package me.daejeong.andromeda.api.dto.response.partner;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 공급사별 공급 제품 응답 DTO
 *
 * <p>사용: GET /suppliers/{supplierId}/products
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>공급사-제품 매핑 정보
 *   <li>공급사별 단가, 리드타임 등 거래 조건 포함
 *   <li>발주 생성 시 공급사별 제품 선택에 활용
 * </ul>
 */
@Builder
public record SupplierProductResponse(
    /* 매핑 ID */
    Long id,

    /* 공급사 ID */
    Long supplierId,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* 카테고리 이름 */
    String categoryName,

    /* 기본 단위 코드 */
    String baseUnitCode,

    /* 공급사 제품 코드 (공급사 측 SKU) */
    String supplierProductCode,

    /* 공급 단가 */
    BigDecimal unitPrice,

    /* 공급 단위 (BOX, EA 등) */
    String supplyUnit,

    /* 최소 주문 수량 */
    BigDecimal minimumOrderQuantity,

    /* 리드타임 (일) */
    Integer leadTimeDays,

    /* 활성 여부 */
    Boolean active,

    /* 비고 */
    String notes,

    /* 등록일시 */
    LocalDateTime createdAt,

    /* 등록자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
