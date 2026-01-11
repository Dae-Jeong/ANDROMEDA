package me.daejeong.andromeda.api.docs.analytics;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 재고 분석 API 문서 */
public final class InventoryAnalyticsDocs {

  private InventoryAnalyticsDocs() {}

  /** GET /api/v1/analytics/inventory/summary - 재고 요약 */
  public static class GetInventorySummary implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 요약";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 재고 분석** - 재고 요약 카드

          ## 기능
          현재 재고 상태의 요약 정보를 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "totalProducts": 250,
              "totalQuantity": 15420,
              "totalValue": 120000000,
              "activeProducts": 235,
              "inactiveProducts": 15,
              "lowStockProducts": 12,
              "outOfStockProducts": 3,
              "overStockProducts": 8,
              "healthStatus": {
                "healthy": 212,
                "warning": 20,
                "critical": 18
              },
              "updatedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 부족 재고: 현재 수량 < 안전재고
          - 품절: 현재 수량 = 0
          - 과잉 재고: 현재 수량 > 최대재고
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/inventory/turnover - 재고 회전율 */
  public static class GetInventoryTurnover implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 회전율";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 재고 분석 > 재고 회전율** - 회전율 분석 테이블/차트

          ## 기능
          지정된 기간의 재고 회전율을 분석합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `startDate` | date | O | 조회 시작일 (YYYY-MM-DD) |
          | `endDate` | date | O | 조회 종료일 (YYYY-MM-DD) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "overallTurnover": 4.5,
              "averageDaysToSell": 81,
              "products": [
                {
                  "productId": 101,
                  "productName": "프리미엄 위젯",
                  "productCode": "WGT-001",
                  "turnoverRate": 8.2,
                  "daysToSell": 44,
                  "averageInventory": 50,
                  "costOfGoodsSold": 41000000,
                  "status": "HIGH"
                },
                {
                  "productId": 102,
                  "productName": "스탠다드 위젯",
                  "productCode": "WGT-002",
                  "turnoverRate": 3.5,
                  "daysToSell": 104,
                  "averageInventory": 120,
                  "costOfGoodsSold": 21000000,
                  "status": "NORMAL"
                }
              ],
              "distribution": {
                "high": 45,
                "normal": 150,
                "low": 55
              },
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 재고 회전율 = 매출원가 / 평균재고금액
          - HIGH: 회전율 >= 6
          - NORMAL: 2 <= 회전율 < 6
          - LOW: 회전율 < 2
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/inventory/aging - 재고 노후화 분석 */
  public static class GetInventoryAging implements ApiDocsProvider {

    @Override
    public String summary() {
      return "재고 노후화 분석";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 재고 분석 > 재고 노후화** - 노후화 분석 차트

          ## 기능
          재고의 노후화 정도를 분석합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "agingBuckets": [
                {
                  "bucket": "0-30일",
                  "productCount": 120,
                  "totalQuantity": 5800,
                  "totalValue": 58000000,
                  "percentage": 48.33
                },
                {
                  "bucket": "31-60일",
                  "productCount": 65,
                  "totalQuantity": 3200,
                  "totalValue": 32000000,
                  "percentage": 26.67
                },
                {
                  "bucket": "61-90일",
                  "productCount": 40,
                  "totalQuantity": 1800,
                  "totalValue": 18000000,
                  "percentage": 15.0
                },
                {
                  "bucket": "90일 이상",
                  "productCount": 25,
                  "totalQuantity": 1200,
                  "totalValue": 12000000,
                  "percentage": 10.0
                }
              ],
              "summary": {
                "totalProducts": 250,
                "averageAge": 42,
                "oldestProductAge": 180,
                "atRiskValue": 12000000
              },
              "analyzedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 재고 연령은 마지막 입고일 기준
          - 90일 이상 재고는 위험 재고로 분류
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/inventory/low-stock-report - 부족 재고 리포트 */
  public static class GetLowStockReport implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부족 재고 리포트";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 재고 분석 > 부족 재고** - 부족 재고 테이블

          ## 기능
          안전재고 미만인 제품 목록을 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "products": [
                {
                  "productId": 101,
                  "productName": "프리미엄 위젯",
                  "productCode": "WGT-001",
                  "categoryName": "전자제품",
                  "currentQuantity": 5,
                  "safetyStock": 20,
                  "maxStock": 100,
                  "shortage": 15,
                  "shortagePercentage": 75.0,
                  "reorderRecommendation": 45,
                  "averageDailySales": 3,
                  "daysUntilStockout": 1.67,
                  "priority": "CRITICAL"
                },
                {
                  "productId": 102,
                  "productName": "스탠다드 위젯",
                  "productCode": "WGT-002",
                  "categoryName": "전자제품",
                  "currentQuantity": 15,
                  "safetyStock": 30,
                  "maxStock": 150,
                  "shortage": 15,
                  "shortagePercentage": 50.0,
                  "reorderRecommendation": 75,
                  "averageDailySales": 2,
                  "daysUntilStockout": 7.5,
                  "priority": "HIGH"
                }
              ],
              "summary": {
                "totalLowStockProducts": 12,
                "criticalCount": 3,
                "highCount": 5,
                "mediumCount": 4,
                "totalShortageValue": 8500000
              },
              "analyzedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - CRITICAL: 품절 예상일 <= 3일
          - HIGH: 품절 예상일 <= 7일
          - MEDIUM: 품절 예상일 > 7일
          - 재주문 권장량 = 최대재고 - 현재수량
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/inventory/dead-stock - 불용 재고 분석 */
  public static class GetDeadStock implements ApiDocsProvider {

    @Override
    public String summary() {
      return "불용 재고 분석";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 재고 분석 > 불용 재고** - 불용 재고 테이블

          ## 기능
          지정된 기간 동안 판매 이력이 없는 재고를 분석합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `thresholdDays` | int | X | 불용 판정 기준 일수 (기본값: 90) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "products": [
                {
                  "productId": 201,
                  "productName": "구형 모델 A",
                  "productCode": "OLD-001",
                  "categoryName": "전자제품",
                  "quantity": 50,
                  "unitCost": 25000,
                  "totalValue": 1250000,
                  "lastSaleDate": "2023-10-15",
                  "daysSinceLastSale": 92,
                  "lastReceiptDate": "2023-09-01",
                  "recommendation": "LIQUIDATE"
                },
                {
                  "productId": 202,
                  "productName": "단종 예정 B",
                  "productCode": "OLD-002",
                  "categoryName": "생활용품",
                  "quantity": 30,
                  "unitCost": 15000,
                  "totalValue": 450000,
                  "lastSaleDate": "2023-09-20",
                  "daysSinceLastSale": 117,
                  "lastReceiptDate": "2023-08-01",
                  "recommendation": "DISCOUNT"
                }
              ],
              "summary": {
                "totalDeadStockProducts": 25,
                "totalQuantity": 850,
                "totalValue": 12500000,
                "percentageOfTotalInventory": 10.42
              },
              "thresholdDays": 90,
              "analyzedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 불용 재고: 지정 기간 동안 판매 이력 없음
          - 권장 조치: LIQUIDATE(청산), DISCOUNT(할인), RETURN(반품), KEEP(유지)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
