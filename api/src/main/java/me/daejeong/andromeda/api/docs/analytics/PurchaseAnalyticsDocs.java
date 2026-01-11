package me.daejeong.andromeda.api.docs.analytics;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 구매 분석 API 문서 */
public final class PurchaseAnalyticsDocs {

  private PurchaseAnalyticsDocs() {}

  /** GET /api/v1/analytics/purchase/summary - 구매 요약 */
  public static class GetPurchaseSummary implements ApiDocsProvider {

    @Override
    public String summary() {
      return "구매 요약";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 구매 분석** - 구매 요약 카드

          ## 기능
          지정된 기간의 구매 요약 정보를 조회합니다.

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
              "totalPurchaseAmount": 85000000,
              "totalOrders": 145,
              "totalQuantity": 8500,
              "averageOrderAmount": 586207,
              "completedOrders": 130,
              "pendingOrders": 10,
              "cancelledOrders": 5,
              "completionRate": 89.66,
              "previousPeriodAmount": 78000000,
              "growthRate": 8.97,
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 완료율 = 완료 주문 / 전체 주문 * 100
          - 성장률은 동일 기간 길이의 이전 기간 대비 계산
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/purchase/by-supplier - 공급업체별 구매 */
  public static class GetPurchaseBySupplier implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급업체별 구매";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 구매 분석 > 공급업체별 구매** - 공급업체별 구매 테이블/차트

          ## 기능
          지정된 기간의 공급업체별 구매 현황을 조회합니다.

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
              "suppliers": [
                {
                  "supplierId": 1,
                  "supplierName": "ABC 공급",
                  "supplierCode": "SUP-001",
                  "totalPurchaseAmount": 35000000,
                  "orderCount": 45,
                  "quantityPurchased": 3500,
                  "averageOrderAmount": 777778,
                  "purchasePercentage": 41.18,
                  "averageLeadTime": 3.5,
                  "onTimeDeliveryRate": 95.5,
                  "rank": 1
                },
                {
                  "supplierId": 2,
                  "supplierName": "XYZ 물류",
                  "supplierCode": "SUP-002",
                  "totalPurchaseAmount": 28000000,
                  "orderCount": 38,
                  "quantityPurchased": 2800,
                  "averageOrderAmount": 736842,
                  "purchasePercentage": 32.94,
                  "averageLeadTime": 4.2,
                  "onTimeDeliveryRate": 88.2,
                  "rank": 2
                }
              ],
              "totalSuppliers": 12,
              "totalPurchaseAmount": 85000000,
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 정렬
          - 구매금액 기준 내림차순
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/analytics/purchase/lead-time - 리드타임 분석 */
  public static class GetLeadTimeAnalysis implements ApiDocsProvider {

    @Override
    public String summary() {
      return "리드타임 분석";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **분석 > 구매 분석 > 리드타임 분석** - 리드타임 분석 테이블/차트

          ## 기능
          지정된 기간의 구매 주문 리드타임을 분석합니다.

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
              "overallMetrics": {
                "averageLeadTime": 4.2,
                "minLeadTime": 1,
                "maxLeadTime": 12,
                "standardDeviation": 2.1,
                "onTimeDeliveryRate": 91.5,
                "totalDeliveries": 130
              },
              "bySupplier": [
                {
                  "supplierId": 1,
                  "supplierName": "ABC 공급",
                  "averageLeadTime": 3.5,
                  "minLeadTime": 2,
                  "maxLeadTime": 6,
                  "onTimeDeliveryRate": 95.5,
                  "deliveryCount": 45,
                  "trend": "IMPROVING"
                },
                {
                  "supplierId": 2,
                  "supplierName": "XYZ 물류",
                  "averageLeadTime": 4.8,
                  "minLeadTime": 3,
                  "maxLeadTime": 10,
                  "onTimeDeliveryRate": 85.2,
                  "deliveryCount": 38,
                  "trend": "STABLE"
                }
              ],
              "distribution": [
                {"range": "1-2일", "count": 25, "percentage": 19.23},
                {"range": "3-4일", "count": 55, "percentage": 42.31},
                {"range": "5-7일", "count": 35, "percentage": 26.92},
                {"range": "8일 이상", "count": 15, "percentage": 11.54}
              ],
              "period": {
                "startDate": "2024-01-01",
                "endDate": "2024-01-31"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 리드타임: 발주일 ~ 입고완료일
          - 정시 납품율: 예정일 이내 납품 비율
          - 트렌드: IMPROVING(개선), STABLE(유지), DECLINING(악화)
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
