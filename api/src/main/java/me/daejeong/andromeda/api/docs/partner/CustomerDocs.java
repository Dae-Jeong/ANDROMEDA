package me.daejeong.andromeda.api.docs.partner;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 고객 관리 API 문서 */
public final class CustomerDocs {

  private CustomerDocs() {}

  /** GET /api/v1/customers - 고객 목록 조회 */
  public static class GetCustomers implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리** - 고객 목록 테이블

          ## 기능
          검색 조건에 맞는 고객 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 고객명/코드 검색 |
          | `customerType` | string | X | 고객 유형 (CORPORATE, INDIVIDUAL) |
          | `active` | boolean | X | 활성 상태 필터링 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "code": "CUST-001",
                "name": "ABC 주식회사",
                "customerType": "CORPORATE",
                "businessRegistrationNumber": "123-45-67890",
                "contactName": "홍길동",
                "contactEmail": "hong@abc.com",
                "contactPhone": "010-1234-5678",
                "shippingAddress": "서울시 강남구...",
                "billingAddress": "서울시 강남구...",
                "notes": null,
                "active": true,
                "createdAt": "2024-01-15T10:30:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 정렬
          - `createdAt` DESC (최신 생성 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/customers/{id} - 고객 상세 조회 */
  public static class GetCustomer implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리 > 상세**

          ## 기능
          특정 고객의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 고객 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "CUST-001",
              "name": "ABC 주식회사",
              "customerType": "CORPORATE",
              "businessRegistrationNumber": "123-45-67890",
              "contactName": "홍길동",
              "contactEmail": "hong@abc.com",
              "contactPhone": "010-1234-5678",
              "shippingAddress": "서울시 강남구 테헤란로 123",
              "billingAddress": "서울시 강남구 테헤란로 123",
              "notes": "VIP 고객",
              "active": true,
              "createdAt": "2024-01-15T10:30:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T10:30:00",
              "updatedBy": 1
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("고객", "CUSTOMER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/customers - 고객 생성 */
  public static class CreateCustomer implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리 > 신규 등록**

          ## 기능
          새로운 고객을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 고객 코드 (유일값, 최대 50자) |
          | `name` | string | O | 고객 이름 (최대 200자) |
          | `customerType` | string | O | 고객 유형 (CORPORATE, INDIVIDUAL) |
          | `businessRegistrationNumber` | string | X | 사업자 등록번호 |
          | `contactName` | string | X | 담당자 이름 (최대 100자) |
          | `contactEmail` | string | X | 담당자 이메일 |
          | `contactPhone` | string | X | 담당자 전화번호 |
          | `shippingAddress` | string | X | 배송 주소 (최대 500자) |
          | `billingAddress` | string | X | 청구 주소 (최대 500자) |
          | `notes` | string | X | 비고 (최대 1000자) |

          ## 요청 예시
          ```json
          {
            "code": "CUST-002",
            "name": "XYZ 주식회사",
            "customerType": "CORPORATE",
            "businessRegistrationNumber": "234-56-78901",
            "contactName": "김철수",
            "contactEmail": "kim@xyz.com",
            "contactPhone": "010-2345-6789",
            "shippingAddress": "서울시 서초구 서초대로 456",
            "billingAddress": "서울시 서초구 서초대로 456",
            "notes": null
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "code": "CUST-002",
              "name": "XYZ 주식회사",
              "customerType": "CORPORATE",
              "businessRegistrationNumber": "234-56-78901",
              "contactName": "김철수",
              "contactEmail": "kim@xyz.com",
              "contactPhone": "010-2345-6789",
              "shippingAddress": "서울시 서초구 서초대로 456",
              "billingAddress": "서울시 서초구 서초대로 456",
              "notes": null,
              "active": true,
              "createdAt": "2024-01-15T14:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T14:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - code는 시스템 내 유일해야 함
          - 법인 고객(CORPORATE)의 경우 사업자등록번호 권장
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/customers/{id} - 고객 수정 */
  public static class UpdateCustomer implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리 > 수정**

          ## 기능
          기존 고객의 정보를 부분 수정합니다.
          변경 이력이 자동으로 생성됩니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 고객 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 고객 이름 |
          | `customerType` | string | X | 고객 유형 |
          | `businessRegistrationNumber` | string | X | 사업자 등록번호 |
          | `contactName` | string | X | 담당자 이름 |
          | `contactEmail` | string | X | 담당자 이메일 |
          | `contactPhone` | string | X | 담당자 전화번호 |
          | `shippingAddress` | string | X | 배송 주소 |
          | `billingAddress` | string | X | 청구 주소 |
          | `notes` | string | X | 비고 |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - code는 수정 불가
          - 수정된 필드만 전송 (부분 수정 지원)
          - 변경 이력이 CustomerHistory에 자동 저장
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("고객", "CUSTOMER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/customers/{id} - 고객 삭제 */
  public static class DeleteCustomer implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리 > 삭제**

          ## 기능
          고객을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 고객 ID |

          ## 비즈니스 규칙
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 삭제된 고객은 목록에서 조회되지 않음
          - 연관된 주문 이력은 보존됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("고객", "CUSTOMER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/customers/{id}/history - 고객 변경 이력 조회 */
  public static class GetCustomerHistory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객 변경 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리 > 상세 > 변경 이력 탭**

          ## 기능
          특정 고객의 변경 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 고객 ID |

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "customerId": 1,
                "customerCode": "CUST-001",
                "customerName": "ABC 주식회사",
                "customerType": "CORPORATE",
                "businessRegistrationNumber": "123-45-67890",
                "contactName": "홍길동",
                "contactEmail": "hong@abc.com",
                "contactPhone": "010-1234-5678",
                "shippingAddress": "서울시 강남구...",
                "billingAddress": "서울시 강남구...",
                "notes": null,
                "validFrom": "2024-01-01T00:00:00",
                "validTo": "2024-01-15T10:30:00",
                "changeReason": "담당자 변경",
                "changedBy": 1,
                "changedByName": "관리자"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 정렬
          - `validFrom` DESC (최근 변경 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("고객", "CUSTOMER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/customers/{id}/sales-summary - 고객별 판매 요약 */
  public static class GetSalesSummary implements ApiDocsProvider {

    @Override
    public String summary() {
      return "고객별 판매 요약";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 고객 관리 > 상세 > 매출 요약 탭**

          ## 기능
          특정 고객의 판매/매출 요약 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 고객 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "customerId": 1,
              "customerCode": "CUST-001",
              "customerName": "ABC 주식회사",
              "totalOrderCount": 150,
              "totalRevenue": 125000000.00,
              "averageOrderAmount": 833333.33,
              "firstOrderDate": "2023-03-15",
              "lastOrderDate": "2024-01-10",
              "periodStartDate": "2024-01-01",
              "periodEndDate": "2024-01-31",
              "periodOrderCount": 12,
              "periodRevenue": 10500000.00,
              "growthRate": 15.5,
              "topProducts": [
                {
                  "productId": 101,
                  "productCode": "PROD-001",
                  "productName": "제품A",
                  "orderCount": 45,
                  "purchasedQuantity": 1500.00,
                  "revenue": 45000000.00,
                  "revenueRatio": 36.0
                }
              ]
            }
          }
          ```

          ## 용도
          - VIP 고객 관리
          - 매출 분석 및 리포트
          - 거래 현황 파악
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("고객", "CUSTOMER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
