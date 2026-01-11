package me.daejeong.andromeda.api.docs.sales;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 주문 관리 API 문서 */
public final class SalesOrderDocs {

  private SalesOrderDocs() {}

  /** GET /api/v1/sales-orders - 주문 목록 조회 */
  public static class GetSalesOrders implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리** - 주문 목록 테이블

          ## 기능
          검색 조건에 맞는 주문 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 주문번호/고객명 검색 |
          | `status` | string | X | 주문 상태 필터링 (PENDING, CONFIRMED, CANCELLED) |
          | `customerId` | long | X | 고객 ID로 필터링 |
          | `orderDateFrom` | date | X | 주문일 시작 |
          | `orderDateTo` | date | X | 주문일 종료 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "orderNumber": "SO-20240115-001",
                "customerId": 10,
                "customerName": "테스트고객",
                "status": "PENDING",
                "totalAmount": 150000,
                "orderDate": "2024-01-15",
                "deliveryDate": "2024-01-20",
                "createdAt": "2024-01-15T10:30:00"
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
          - `orderDate` DESC (최신 주문일 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/sales-orders/{id} - 주문 상세 조회 */
  public static class GetSalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세**

          ## 기능
          특정 주문의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "SO-20240115-001",
              "customerId": 10,
              "customerName": "테스트고객",
              "status": "CONFIRMED",
              "totalAmount": 150000,
              "orderDate": "2024-01-15",
              "deliveryDate": "2024-01-20",
              "shippingAddress": "서울시 강남구 테헤란로 123",
              "memo": "긴급 배송 요청",
              "confirmedAt": "2024-01-15T11:00:00",
              "confirmedBy": "관리자",
              "createdAt": "2024-01-15T10:30:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/sales-orders - 주문 생성 */
  public static class CreateSalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 신규 등록**

          ## 기능
          새로운 주문을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `customerId` | long | O | 고객 ID |
          | `orderDate` | date | O | 주문일 |
          | `deliveryDate` | date | X | 배송 예정일 |
          | `shippingAddress` | string | X | 배송 주소 |
          | `memo` | string | X | 메모 |
          | `items` | array | O | 주문 품목 목록 |
          | `items[].productId` | long | O | 상품 ID |
          | `items[].quantity` | int | O | 수량 |
          | `items[].unitPrice` | decimal | O | 단가 |

          ## 요청 예시
          ```json
          {
            "customerId": 10,
            "orderDate": "2024-01-15",
            "deliveryDate": "2024-01-20",
            "shippingAddress": "서울시 강남구 테헤란로 123",
            "memo": "긴급 배송 요청",
            "items": [
              {
                "productId": 100,
                "quantity": 10,
                "unitPrice": 15000
              }
            ]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "SO-20240115-001",
              "customerId": 10,
              "customerName": "테스트고객",
              "status": "PENDING",
              "totalAmount": 150000,
              "orderDate": "2024-01-15",
              "deliveryDate": "2024-01-20",
              "createdAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 주문번호는 자동 생성됨 (SO-YYYYMMDD-NNN)
          - 초기 상태는 PENDING
          - 최소 1개 이상의 품목 필수
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/sales-orders/{id} - 주문 수정 */
  public static class UpdateSalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 수정**

          ## 기능
          기존 주문의 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `deliveryDate` | date | X | 배송 예정일 |
          | `shippingAddress` | string | X | 배송 주소 |
          | `memo` | string | X | 메모 |

          ## 비즈니스 규칙
          - PENDING 상태에서만 수정 가능
          - 품목 수정은 별도 API 사용 (SalesOrderItem)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/sales-orders/{id} - 주문 삭제 */
  public static class DeleteSalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 삭제**

          ## 기능
          주문을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

          ## 비즈니스 규칙
          - PENDING 상태에서만 삭제 가능
          - Soft Delete로 처리됨
          - 연관된 주문 품목도 함께 삭제됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/sales-orders/{id}/confirm - 주문 확정 */
  public static class ConfirmSalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 확정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 확정**

          ## 기능
          주문을 확정하고 FIFO 방식으로 재고를 할당합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `confirmedBy` | string | X | 확정자 |
          | `memo` | string | X | 확정 메모 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "SO-20240115-001",
              "status": "CONFIRMED",
              "confirmedAt": "2024-01-15T11:00:00",
              "confirmedBy": "관리자"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 확정 가능
          - FIFO 순서로 LOT 재고 자동 할당
          - 재고 부족 시 확정 실패
          - 확정 시 SalesOrderAllocation 생성
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/sales-orders/{id}/cancel - 주문 취소 */
  public static class CancelSalesOrder implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 취소";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 취소**

          ## 기능
          주문을 취소하고 할당된 재고를 해제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `reason` | string | O | 취소 사유 |
          | `cancelledBy` | string | X | 취소자 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "orderNumber": "SO-20240115-001",
              "status": "CANCELLED",
              "cancelledAt": "2024-01-15T12:00:00",
              "cancelReason": "고객 요청"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING, CONFIRMED 상태에서 취소 가능
          - CONFIRMED 상태에서 취소 시 할당된 재고 예약 해제
          - 출고 시작 후에는 취소 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/sales-orders/{id}/stock-check - 주문 재고 확인 */
  public static class CheckStock implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문 재고 확인";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 재고 확인**

          ## 기능
          주문 품목별 재고 가용량을 확인합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "orderId": 1,
              "orderNumber": "SO-20240115-001",
              "isAvailable": true,
              "items": [
                {
                  "productId": 100,
                  "productName": "상품A",
                  "requestedQuantity": 10,
                  "availableQuantity": 50,
                  "isAvailable": true
                }
              ]
            }
          }
          ```

          ## 비즈니스 규칙
          - 가용 재고 = 전체 재고 - 예약된 재고
          - 주문 확정 전 재고 확인 권장
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/sales-orders/{id}/outbound-shipments - 주문별 출고 목록 조회 */
  public static class GetOutboundShipments implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주문별 출고 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **판매 > 주문 관리 > 상세 > 출고 목록**

          ## 기능
          특정 주문에 연관된 출고 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 주문 ID |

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
                "shipmentNumber": "SH-20240115-001",
                "salesOrderId": 1,
                "status": "PENDING",
                "trackingNumber": null,
                "createdAt": "2024-01-15T14:00:00"
              }
            ],
            "pagination": {
              "nextCursor": null,
              "hasMore": false,
              "limit": 20
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("주문", "SALES_ORDER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
