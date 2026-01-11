package me.daejeong.andromeda.api.docs.inventory;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** LOT 관리 API 문서 */
public final class LotDocs {

  private LotDocs() {}

  /** GET /api/v1/lots - LOT 목록 조회 */
  public static class GetLots implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리** - LOT 목록 테이블

          ## 기능
          검색 조건에 맞는 LOT 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | X | 제품 ID로 필터링 |
          | `supplierId` | long | X | 공급사 ID로 필터링 |
          | `keyword` | string | X | LOT 번호 검색 |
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
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotNumber": "LOT-2024-001",
                "manufactureDate": "2024-01-01",
                "expirationDate": "2025-01-01",
                "supplierId": 1,
                "supplierName": "대한물류",
                "notes": null,
                "active": true,
                "createdAt": "2024-01-05T10:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-05T10:00:00",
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
          - `manufactureDate` DESC (최신 제조일 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/lots/{id} - LOT 상세 조회 */
  public static class GetLot implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리 > 상세**

          ## 기능
          특정 LOT의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | LOT ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotNumber": "LOT-2024-001",
              "manufactureDate": "2024-01-01",
              "expirationDate": "2025-01-01",
              "supplierId": 1,
              "supplierName": "대한물류",
              "notes": "1차 입고분",
              "active": true,
              "createdAt": "2024-01-05T10:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-05T10:00:00",
              "updatedBy": 1
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("LOT", "LOT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/lots - LOT 생성 */
  public static class CreateLot implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리 > 신규 등록**
          **입고 검수 시 자동 생성**

          ## 기능
          새로운 LOT를 생성합니다.
          주로 입고 검수 시 자동으로 생성됩니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `lotNumber` | string | O | LOT 번호 (최대 100자) |
          | `manufactureDate` | date | O | 제조일 (FIFO 정렬 기준) |
          | `expirationDate` | date | X | 유통기한 |
          | `supplierId` | long | X | 공급사 ID |
          | `notes` | string | X | 메모 (최대 1000자) |

          ## 요청 예시
          ```json
          {
            "productId": 101,
            "lotNumber": "LOT-2024-002",
            "manufactureDate": "2024-01-10",
            "expirationDate": "2025-01-10",
            "supplierId": 1,
            "notes": "2차 입고분"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "lotNumber": "LOT-2024-002",
              "manufactureDate": "2024-01-10",
              "expirationDate": "2025-01-10",
              "supplierId": 1,
              "supplierName": "대한물류",
              "notes": "2차 입고분",
              "active": true,
              "createdAt": "2024-01-10T14:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-10T14:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - lotNumber는 제품별로 유일해야 함
          - manufactureDate는 FIFO 출고 순서의 기준
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("제품/공급사", "NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/lots/{id} - LOT 수정 */
  public static class UpdateLot implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리 > 수정**

          ## 기능
          기존 LOT의 정보를 부분 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | LOT ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `expirationDate` | date | X | 유통기한 |
          | `notes` | string | X | 메모 |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - productId, lotNumber, manufactureDate는 수정 불가
          - 수정된 필드만 전송 (부분 수정 지원)
          - 비활성화 시 해당 LOT의 재고는 가용 재고에서 제외됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("LOT", "LOT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/lots/{id} - LOT 삭제 */
  public static class DeleteLot implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리 > 삭제**

          ## 기능
          LOT를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | LOT ID |

          ## 비즈니스 규칙
          - 재고가 있는 LOT는 삭제 불가
          - Soft Delete로 처리됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("LOT", "LOT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/lots/{id}/inventory - LOT별 재고 조회 */
  public static class GetLotInventory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT별 재고 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리 > 상세 > 재고 현황 탭**

          ## 기능
          특정 LOT의 전체 로케이션별 재고를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | LOT ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "lotId": 1,
              "lotNumber": "LOT-2024-001",
              "productId": 101,
              "productCode": "PROD-001",
              "productName": "제품A",
              "baseUnitCode": "EA",
              "manufactureDate": "2024-01-01",
              "expirationDate": "2025-01-01",
              "status": "ACTIVE",
              "totalQuantity": 1500.00,
              "totalReservedQuantity": 200.00,
              "totalAvailableQuantity": 1300.00,
              "locations": [
                {
                  "inventoryId": 1,
                  "warehouseId": 1,
                  "warehouseCode": "WH-001",
                  "warehouseName": "본사 창고",
                  "locationId": 1,
                  "locationCode": "A-01-01",
                  "quantity": 500.00,
                  "reservedQuantity": 100.00,
                  "availableQuantity": 400.00
                }
              ]
            }
          }
          ```

          ## 용도
          - LOT 추적 및 이력 관리
          - 재고 실사
          - LOT별 분포 현황 파악
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("LOT", "LOT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/lots/{id}/transactions - LOT별 거래 이력 조회 */
  public static class GetLotTransactions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "LOT별 거래 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > LOT 관리 > 상세 > 거래 이력 탭**

          ## 기능
          특정 LOT의 재고 거래 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | LOT ID |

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
                "transactionType": "INBOUND",
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "lotId": 1,
                "lotNumber": "LOT-2024-001",
                "locationId": 1,
                "locationCode": "A-01-01",
                "toLocationId": null,
                "toLocationCode": null,
                "quantity": 500.00,
                "beforeQuantity": 0.00,
                "afterQuantity": 500.00,
                "unit": "EA",
                "referenceType": "INBOUND_RECEIPT",
                "referenceId": 1,
                "reason": "입고 검수 완료",
                "transactedAt": "2024-01-05T10:00:00",
                "transactedBy": 1,
                "transactedByName": "관리자"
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
          - `transactedAt` DESC (최신 거래 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("LOT", "LOT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/lots/expiring-soon - 유통기한 임박 LOT 목록 */
  public static class GetExpiringSoonLots implements ApiDocsProvider {

    @Override
    public String summary() {
      return "유통기한 임박 LOT 목록";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **재고 관리 > 알림 > 유통기한 임박**
          **대시보드 > 유통기한 임박 위젯**

          ## 기능
          유통기한이 임박한 LOT 목록을 조회합니다.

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
                "id": 5,
                "productId": 103,
                "productCode": "PROD-003",
                "productName": "제품C",
                "lotNumber": "LOT-2023-050",
                "manufactureDate": "2023-06-01",
                "expirationDate": "2024-02-01",
                "supplierId": 2,
                "supplierName": "한국무역",
                "notes": null,
                "active": true,
                "createdAt": "2023-06-05T10:00:00",
                "createdBy": 1,
                "updatedAt": "2023-06-05T10:00:00",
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

          ## 비즈니스 규칙
          - 유통기한 30일 이내 LOT 조회
          - 재고가 있는 LOT만 대상
          - 유통기한 가까운 순으로 정렬
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }
}
