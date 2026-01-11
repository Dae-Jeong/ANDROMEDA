package me.daejeong.andromeda.api.docs.outbound;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 출고 배송 관리 API 문서 */
public final class OutboundShipmentDocs {

  private OutboundShipmentDocs() {}

  /** GET /api/v1/outbound-shipments - 출고 배송 목록 조회 */
  public static class GetOutboundShipments implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 배송 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리** - 출고 배송 목록 테이블

          ## 기능
          검색 조건에 맞는 출고 배송 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 배송번호/주문번호 검색 |
          | `status` | string | X | 배송 상태 (PENDING, SHIPPED, DELIVERED, CANCELLED) |
          | `salesOrderId` | long | X | 주문 ID로 필터링 |
          | `carrierId` | long | X | 배송사 ID로 필터링 |
          | `shipDateFrom` | date | X | 배송일 시작 |
          | `shipDateTo` | date | X | 배송일 종료 |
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
                "salesOrderId": 10,
                "salesOrderNumber": "SO-20240115-001",
                "customerName": "테스트고객",
                "status": "PENDING",
                "carrierName": "CJ대한통운",
                "trackingNumber": null,
                "boxCount": 2,
                "totalWeight": 5.5,
                "shippingAddress": "서울시 강남구 테헤란로 123",
                "createdAt": "2024-01-15T14:00:00"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6MTB9",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 상태 설명
          - `PENDING`: 배송 준비 중
          - `SHIPPED`: 배송 중 (배송 시작됨)
          - `DELIVERED`: 배송 완료
          - `CANCELLED`: 배송 취소

          ## 정렬
          - `createdAt` DESC (최신 생성 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/outbound-shipments/{id} - 출고 배송 상세 조회 */
  public static class GetOutboundShipment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 배송 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 상세**

          ## 기능
          특정 출고 배송의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 출고 배송 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "shipmentNumber": "SH-20240115-001",
              "salesOrderId": 10,
              "salesOrderNumber": "SO-20240115-001",
              "packingTaskId": 5,
              "packingTaskNumber": "PA-20240115-001",
              "customerName": "테스트고객",
              "customerPhone": "010-1234-5678",
              "status": "SHIPPED",
              "carrierId": 1,
              "carrierName": "CJ대한통운",
              "trackingNumber": "1234567890",
              "boxCount": 2,
              "totalWeight": 5.5,
              "shippingAddress": "서울시 강남구 테헤란로 123",
              "shippedAt": "2024-01-15T16:00:00",
              "deliveredAt": null,
              "estimatedDeliveryDate": "2024-01-17",
              "memo": "부재 시 경비실 보관",
              "createdAt": "2024-01-15T14:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/outbound-shipments - 출고 배송 생성 */
  public static class CreateOutboundShipment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 배송 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 신규 생성**

          ## 기능
          새로운 출고 배송을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `salesOrderId` | long | O | 판매 주문 ID |
          | `packingTaskId` | long | X | 패킹 작업 ID |
          | `carrierId` | long | X | 배송사 ID |
          | `shippingAddress` | string | X | 배송 주소 (미입력 시 주문 주소 사용) |
          | `estimatedDeliveryDate` | date | X | 예상 배송일 |
          | `memo` | string | X | 메모 |

          ## 요청 예시
          ```json
          {
            "salesOrderId": 10,
            "packingTaskId": 5,
            "carrierId": 1,
            "estimatedDeliveryDate": "2024-01-17",
            "memo": "부재 시 경비실 보관"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "shipmentNumber": "SH-20240115-001",
              "salesOrderId": 10,
              "salesOrderNumber": "SO-20240115-001",
              "status": "PENDING",
              "createdAt": "2024-01-15T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 주문이 CONFIRMED 상태여야 생성 가능
          - 배송번호는 자동 생성됨 (SH-YYYYMMDD-NNN)
          - 초기 상태는 PENDING
          - 패킹 완료 시 자동 생성 옵션 있음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/outbound-shipments/{id} - 출고 배송 삭제 */
  public static class DeleteOutboundShipment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "출고 배송 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 삭제**

          ## 기능
          출고 배송을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 출고 배송 ID |

          ## 비즈니스 규칙
          - PENDING 상태에서만 삭제 가능
          - 배송 시작 후에는 삭제 불가
          - Soft Delete로 처리됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/outbound-shipments/{id}/ship - 배송 시작 */
  public static class ShipOutbound implements ApiDocsProvider {

    @Override
    public String summary() {
      return "배송 시작";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 배송 시작**

          ## 기능
          배송을 시작하고 재고를 차감합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 출고 배송 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `carrierId` | long | O | 배송사 ID |
          | `trackingNumber` | string | O | 송장번호 |
          | `memo` | string | X | 메모 |

          ## 요청 예시
          ```json
          {
            "carrierId": 1,
            "trackingNumber": "1234567890"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "shipmentNumber": "SH-20240115-001",
              "status": "SHIPPED",
              "carrierName": "CJ대한통운",
              "trackingNumber": "1234567890",
              "shippedAt": "2024-01-15T16:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - PENDING 상태에서만 배송 시작 가능
          - 배송 시작 시 할당된 재고(LOT)에서 수량 차감
          - 배송사 및 송장번호 필수 입력
          - 상태가 SHIPPED로 변경됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/outbound-shipments/{id}/complete - 배송 완료 */
  public static class CompleteOutbound implements ApiDocsProvider {

    @Override
    public String summary() {
      return "배송 완료";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 배송 완료**

          ## 기능
          배송 완료 처리합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 출고 배송 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `deliveredAt` | datetime | X | 실제 배송 완료 시각 (미입력 시 현재 시각) |
          | `receiverName` | string | X | 수령인 이름 |
          | `memo` | string | X | 완료 메모 |

          ## 요청 예시
          ```json
          {
            "receiverName": "홍길동",
            "memo": "경비실 수령"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "shipmentNumber": "SH-20240115-001",
              "status": "DELIVERED",
              "deliveredAt": "2024-01-17T10:00:00",
              "receiverName": "홍길동"
            }
          }
          ```

          ## 비즈니스 규칙
          - SHIPPED 상태에서만 완료 가능
          - 상태가 DELIVERED로 변경됨
          - 관련 주문 상태도 업데이트 (전체 배송 완료 시)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/outbound-shipments/{id}/tracking - 배송 추적 조회 */
  public static class GetShipmentTracking implements ApiDocsProvider {

    @Override
    public String summary() {
      return "배송 추적 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **출고 > 배송 관리 > 상세 > 배송 추적**

          ## 기능
          배송사 API를 통해 실시간 배송 추적 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 출고 배송 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "shipmentId": 1,
              "shipmentNumber": "SH-20240115-001",
              "carrierName": "CJ대한통운",
              "trackingNumber": "1234567890",
              "currentStatus": "배송중",
              "estimatedDeliveryDate": "2024-01-17",
              "trackingHistory": [
                {
                  "datetime": "2024-01-15T16:00:00",
                  "status": "집하",
                  "location": "서울 강남 대리점",
                  "description": "상품을 인수하였습니다."
                },
                {
                  "datetime": "2024-01-15T20:00:00",
                  "status": "이동중",
                  "location": "서울 Hub",
                  "description": "상품이 이동중입니다."
                },
                {
                  "datetime": "2024-01-16T06:00:00",
                  "status": "배송중",
                  "location": "서울 서초 대리점",
                  "description": "배송기사가 배송중입니다."
                }
              ]
            }
          }
          ```

          ## 비즈니스 규칙
          - SHIPPED 상태에서만 조회 가능
          - 배송사 연동이 필요함
          - 캐싱 적용 (5분)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("출고 배송", "OUTBOUND_SHIPMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
