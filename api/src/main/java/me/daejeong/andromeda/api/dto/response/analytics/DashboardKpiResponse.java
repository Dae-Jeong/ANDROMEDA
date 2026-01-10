package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 대시보드 KPI 응답 DTO
 *
 * <p>주요 지표 한눈에 확인
 */
@Builder
public record DashboardKpiResponse(
    /* 기준일 */
    LocalDate date,

    /* === 매출 KPI === */

    /* 오늘 매출 */
    BigDecimal todayRevenue,

    /* 이번 달 매출 */
    BigDecimal monthlyRevenue,

    /* 전월 대비 증감률 (%) */
    BigDecimal monthlyGrowthRate,

    /* 오늘 주문 건수 */
    Long todayOrderCount,

    /* === 재고 KPI === */

    /* 총 재고 가치 (수량 × 원가) */
    BigDecimal totalInventoryValue,

    /* 재고 부족 제품 수 */
    Long lowStockProductCount,

    /* 유통기한 임박 LOT 수 */
    Long expiringLotCount,

    /* === 작업 KPI === */

    /* 승인 대기 발주서 수 */
    Long pendingPurchaseOrderCount,

    /* 검수 대기 입고 수 */
    Long pendingInboundCount,

    /* 피킹 대기 작업 수 */
    Long pendingPickingTaskCount,

    /* 출고 대기 건수 */
    Long pendingShipmentCount) {}
