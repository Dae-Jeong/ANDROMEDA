package me.daejeong.andromeda.api.docs.analytics;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 대시보드 API 문서 */
public final class DashboardDocs {

  private DashboardDocs() {}

  /** GET /api/v1/dashboard/kpi - 대시보드 KPI 조회 */
  public static class GetKpi implements ApiDocsProvider {

    @Override
    public String summary() {
      return "대시보드 KPI 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **메인 > 대시보드** - 상단 KPI 카드

          ## 기능
          대시보드의 핵심 성과 지표(KPI)를 조회합니다.

          ## 주요 KPI
          - 오늘 매출액
          - 금주 매출액
          - 금월 매출액
          - 재고 가치
          - 부족 재고 품목 수
          - 처리 대기 주문 수

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "todaySales": 1500000,
              "weekSales": 8500000,
              "monthSales": 35000000,
              "inventoryValue": 120000000,
              "lowStockCount": 12,
              "pendingOrderCount": 5,
              "salesGrowthRate": 15.5,
              "updatedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - KPI 데이터는 실시간으로 계산됨
          - 매출 성장률은 전월 대비 계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/dashboard/alerts - 대시보드 알림 조회 */
  public static class GetAlerts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "대시보드 알림 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **메인 > 대시보드** - 알림 카드

          ## 기능
          대시보드에 표시할 긴급 알림 및 주의 사항을 조회합니다.

          ## 알림 유형
          - 재고 부족 경고
          - 유통기한 임박 제품
          - 미처리 주문 경고
          - 미확인 입고 건

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "alerts": [
                {
                  "type": "LOW_STOCK",
                  "severity": "HIGH",
                  "message": "상품 A 재고 부족 (현재: 5개, 안전재고: 20개)",
                  "targetId": 123,
                  "createdAt": "2024-01-15T09:00:00"
                },
                {
                  "type": "EXPIRING_SOON",
                  "severity": "MEDIUM",
                  "message": "상품 B 유통기한 7일 이내 (수량: 50개)",
                  "targetId": 456,
                  "createdAt": "2024-01-15T08:30:00"
                }
              ],
              "totalCount": 15,
              "highSeverityCount": 3,
              "mediumSeverityCount": 7,
              "lowSeverityCount": 5
            }
          }
          ```

          ## 비즈니스 규칙
          - 심각도(HIGH/MEDIUM/LOW) 순으로 정렬
          - 최근 24시간 이내 알림만 표시
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/dashboard/recent-activities - 최근 활동 조회 */
  public static class GetRecentActivities implements ApiDocsProvider {

    @Override
    public String summary() {
      return "최근 활동 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **메인 > 대시보드** - 최근 활동 카드

          ## 기능
          시스템 내 최근 활동 내역을 조회합니다.

          ## 활동 유형
          - 주문 생성/수정/완료
          - 입고 처리
          - 출고 처리
          - 재고 조정
          - 사용자 로그인

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "activities": [
                {
                  "id": 1001,
                  "type": "ORDER_CREATED",
                  "description": "주문 #ORD-2024-0150 생성",
                  "userName": "홍길동",
                  "targetId": 150,
                  "createdAt": "2024-01-15T10:25:00"
                },
                {
                  "id": 1000,
                  "type": "STOCK_IN",
                  "description": "상품 A 50개 입고 완료",
                  "userName": "김철수",
                  "targetId": 123,
                  "createdAt": "2024-01-15T10:20:00"
                }
              ]
            }
          }
          ```

          ## 비즈니스 규칙
          - 최근 20건의 활동만 표시
          - 생성일시 역순으로 정렬
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
