package me.daejeong.andromeda.api.docs.analytics;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 매출 분석 API 문서 */
public final class SalesAnalyticsDocs {

  private SalesAnalyticsDocs() {}

  /** GET /api/v1/analytics/sales/summary - 매출 요약 */
  public static class GetSalesSummary implements ApiDocsProvider {

    @Override
    public String summary() {
      return "매출 요약";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 매출 분석** - 매출 요약 카드

          ## 기능
          지정된 기간의 매출 요약 정보를 조회합니다.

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
              "totalSales": 150000000,
              "totalOrders": 320,
              "averageOrderValue": 468750,
              "totalQuantity": 1520,
              "returnAmount": 2500000,
              "netSales": 147500000,
              "previousPeriodSales": 130000000,
              "growthRate": 13.46,
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 성장률은 동일 기간 길이의 이전 기간 대비 계산
          - 순매출 = 총매출 - 반품금액
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/sales/by-customer - 고객별 매출 */
  public static class GetSalesByCustomer implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객별 매출";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 매출 분석 > 고객별 매출** - 고객별 매출 테이블/차트

          ## 기능
          지정된 기간의 고객별 매출 현황을 조회합니다.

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
              "customers": [
                {
                  "customerId": 1,
                  "customerName": "ABC 유통",
                  "totalSales": 45000000,
                  "orderCount": 85,
                  "averageOrderValue": 529412,
                  "salesPercentage": 30.0,
                  "rank": 1
                },
                {
                  "customerId": 2,
                  "customerName": "XYZ 마트",
                  "totalSales": 32000000,
                  "orderCount": 62,
                  "averageOrderValue": 516129,
                  "salesPercentage": 21.3,
                  "rank": 2
                }
              ],
              "totalCustomers": 45,
              "totalSales": 150000000,
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 정렬
          - 매출액 기준 내림차순
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/sales/by-product - 제품별 매출 */
  public static class GetSalesByProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품별 매출";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 매출 분석 > 제품별 매출** - 제품별 매출 테이블/차트

          ## 기능
          지정된 기간의 제품별 매출 현황을 조회합니다.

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
              "products": [
                {
                  "productId": 101,
                  "productName": "프리미엄 위젯",
                  "productCode": "WGT-001",
                  "categoryName": "전자제품",
                  "totalSales": 28000000,
                  "quantitySold": 280,
                  "averagePrice": 100000,
                  "salesPercentage": 18.67,
                  "rank": 1
                },
                {
                  "productId": 102,
                  "productName": "스탠다드 위젯",
                  "productCode": "WGT-002",
                  "categoryName": "전자제품",
                  "totalSales": 22000000,
                  "quantitySold": 440,
                  "averagePrice": 50000,
                  "salesPercentage": 14.67,
                  "rank": 2
                }
              ],
              "totalProducts": 85,
              "totalSales": 150000000,
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 정렬
          - 매출액 기준 내림차순
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/sales/by-category - 카테고리별 매출 */
  public static class GetSalesByCategory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리별 매출";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 매출 분석 > 카테고리별 매출** - 카테고리별 매출 차트

          ## 기능
          지정된 기간의 카테고리별 매출 현황을 조회합니다.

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
              "categories": [
                {
                  "categoryId": 1,
                  "categoryName": "전자제품",
                  "totalSales": 65000000,
                  "productCount": 25,
                  "orderCount": 145,
                  "salesPercentage": 43.33
                },
                {
                  "categoryId": 2,
                  "categoryName": "생활용품",
                  "totalSales": 45000000,
                  "productCount": 40,
                  "orderCount": 120,
                  "salesPercentage": 30.0
                }
              ],
              "totalCategories": 8,
              "totalSales": 150000000,
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 정렬
          - 매출액 기준 내림차순
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/sales/trend - 매출 추이 */
  public static class GetSalesTrend implements ApiDocsProvider {

    @Override
    public String summary() {
      return "매출 추이";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 매출 분석 > 매출 추이** - 매출 추이 라인 차트

          ## 기능
          지정된 기간의 매출 추이를 시계열로 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `startDate` | date | O | 조회 시작일 (YYYY-MM-DD) |
          | `endDate` | date | O | 조회 종료일 (YYYY-MM-DD) |
          | `granularity` | string | X | 집계 단위 (DAILY/WEEKLY/MONTHLY, 기본값: DAILY) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "trendData": [
                {
                  "date": "2024-01-01",
                  "sales": 4500000,
                  "orderCount": 12,
                  "quantitySold": 48
                },
                {
                  "date": "2024-01-02",
                  "sales": 5200000,
                  "orderCount": 15,
                  "quantitySold": 62
                },
                {
                  "date": "2024-01-03",
                  "sales": 4800000,
                  "orderCount": 11,
                  "quantitySold": 45
                }
              ],
              "summary": {
                "totalSales": 150000000,
                "averageDailySales": 4838710,
                "maxSales": 8500000,
                "minSales": 2100000,
                "maxSalesDate": "2024-01-20",
                "minSalesDate": "2024-01-07"
              },
              "granularity": "DAILY",
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - DAILY: 일별 데이터
          - WEEKLY: 주별 데이터 (월요일 시작)
          - MONTHLY: 월별 데이터
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/sales/revenue-recognition - 수익 인식 분석 */
  public static class GetRevenueRecognition implements ApiDocsProvider {

    @Override
    public String summary() {
      return "수익 인식 분석";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 매출 분석 > 수익 인식** - 수익 인식 분석 테이블

          ## 기능
          지정된 기간의 수익 인식 현황을 분석합니다.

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
              "recognizedRevenue": 145000000,
              "deferredRevenue": 5000000,
              "totalRevenue": 150000000,
              "recognitionRate": 96.67,
              "breakdown": [
                {
                  "category": "즉시인식",
                  "amount": 120000000,
                  "percentage": 80.0
                },
                {
                  "category": "기간인식",
                  "amount": 25000000,
                  "percentage": 16.67
                },
                {
                  "category": "이연수익",
                  "amount": 5000000,
                  "percentage": 3.33
                }
              ],
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 인식수익: 해당 기간에 수익으로 인식된 금액
          - 이연수익: 아직 수익으로 인식되지 않은 금액
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
