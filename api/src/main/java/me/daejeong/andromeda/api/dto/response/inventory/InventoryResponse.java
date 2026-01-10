package me.daejeong.andromeda.api.dto.response.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/* 재고 응답 DTO */
@Builder
public record InventoryResponse(
    /* 재고 ID */
    Long id,

    /* 제품 ID */
    Long productId,

    /* 제품 코드 */
    String productCode,

    /* 제품 이름 */
    String productName,

    /* LOT ID */
    Long lotId,

    /* LOT 번호 */
    String lotNumber,

    /* 로케이션 ID */
    Long locationId,

    /* 로케이션 코드 */
    String locationCode,

    /* 창고 ID */
    Long warehouseId,

    /* 창고 이름 */
    String warehouseName,

    /* 총 수량 */
    BigDecimal quantity,

    /* 예약 수량 */
    BigDecimal reservedQuantity,

    /* 가용 수량 (quantity - reservedQuantity) */
    BigDecimal availableQuantity,

    /* 기본 단위 */
    String baseUnit,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
