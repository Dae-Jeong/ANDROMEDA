package me.daejeong.andromeda.common.dto.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 재고 정보
 *
 * @param id 재고 ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param lotId LOT ID
 * @param lotNumber LOT 번호
 * @param locationId 로케이션 ID
 * @param locationCode 로케이션 코드
 * @param warehouseId 창고 ID
 * @param warehouseName 창고 이름
 * @param quantity 총 수량
 * @param reservedQuantity 예약 수량
 * @param availableQuantity 가용 수량
 * @param baseUnit 기본 단위
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record InventoryInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    Long lotId,
    String lotNumber,
    Long locationId,
    String locationCode,
    Long warehouseId,
    String warehouseName,
    BigDecimal quantity,
    BigDecimal reservedQuantity,
    BigDecimal availableQuantity,
    String baseUnit,
    LocalDateTime updatedAt,
    Long updatedBy) {}
