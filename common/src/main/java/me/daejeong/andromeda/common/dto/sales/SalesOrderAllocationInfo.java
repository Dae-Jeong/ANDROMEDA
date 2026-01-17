package me.daejeong.andromeda.common.dto.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 주문 LOT 할당 정보
 *
 * @param id 할당 ID
 * @param salesOrderItemId 주문 품목 ID
 * @param lotId LOT ID
 * @param lotNumber LOT 번호
 * @param manufactureDate 제조일
 * @param expirationDate 유통기한
 * @param allocatedQuantity 할당 수량 (기본 단위)
 * @param locationId 로케이션 ID
 * @param locationCode 로케이션 코드
 * @param picked 피킹 여부
 */
@Builder
public record SalesOrderAllocationInfo(
    Long id,
    Long salesOrderItemId,
    Long lotId,
    String lotNumber,
    LocalDate manufactureDate,
    LocalDate expirationDate,
    BigDecimal allocatedQuantity,
    Long locationId,
    String locationCode,
    Boolean picked) {}
