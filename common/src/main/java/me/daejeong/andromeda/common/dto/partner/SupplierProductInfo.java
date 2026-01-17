package me.daejeong.andromeda.common.dto.partner;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 공급사별 공급 제품 정보
 *
 * @param id 매핑 ID
 * @param supplierId 공급사 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param categoryName 카테고리 이름
 * @param baseUnitCode 기본 단위 코드
 * @param supplierProductCode 공급사 제품 코드 (공급사 측 SKU)
 * @param unitPrice 공급 단가
 * @param supplyUnit 공급 단위 (BOX, EA 등)
 * @param minimumOrderQuantity 최소 주문 수량
 * @param leadTimeDays 리드타임 (일)
 * @param active 활성 여부
 * @param notes 비고
 * @param createdAt 등록일시
 * @param createdBy 등록자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record SupplierProductInfo(
    Long id,
    Long supplierId,
    Long productId,
    String productCode,
    String productName,
    String categoryName,
    String baseUnitCode,
    String supplierProductCode,
    BigDecimal unitPrice,
    String supplyUnit,
    BigDecimal minimumOrderQuantity,
    Integer leadTimeDays,
    Boolean active,
    String notes,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
