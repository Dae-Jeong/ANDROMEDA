package me.daejeong.andromeda.api.dto.response.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 주문 LOT 할당 응답 DTO
 *
 * <p>생성 시점: 주문 확정 (confirm) 시 FIFO 순서로 자동 생성
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>품목별로 어떤 LOT에서 얼마나 할당되었는지 추적
 *   <li>피킹 시 이 정보를 기반으로 피킹 리스트 생성
 *   <li>재고 불일치 시 재할당 가능
 * </ul>
 */
@Builder
public record SalesOrderAllocationResponse(
    /* 할당 ID */
    Long id,

    /* 주문 품목 ID */
    Long salesOrderItemId,

    /* LOT ID */
    Long lotId,

    /* LOT 번호 */
    String lotNumber,

    /* 제조일 (FIFO 정렬 기준) */
    LocalDate manufactureDate,

    /* 유통기한 */
    LocalDate expirationDate,

    /* 할당 수량 (기본 단위) */
    BigDecimal allocatedQuantity,

    /* 로케이션 ID */
    Long locationId,

    /* 로케이션 코드 */
    String locationCode,

    /* 피킹 여부 */
    Boolean picked) {}
