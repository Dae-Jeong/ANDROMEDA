package me.daejeong.andromeda.api.docs.partner;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 공급사 관리 API 문서 */
public final class SupplierDocs {

  private SupplierDocs() {}

  /** GET /api/v1/suppliers - 공급사 목록 조회 */
  public static class GetSuppliers implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리** - 공급사 목록 테이블

          ## 기능
          검색 조건에 맞는 공급사 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 공급사명/코드 검색 |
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
                "code": "SUP-001",
                "name": "대한물류",
                "businessRegistrationNumber": "111-22-33333",
                "contactName": "이영희",
                "contactEmail": "lee@daehan.com",
                "contactPhone": "010-9876-5432",
                "address": "경기도 성남시 분당구...",
                "notes": null,
                "active": true,
                "createdAt": "2024-01-10T09:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-10T09:00:00",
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

  /** GET /api/v1/suppliers/{id} - 공급사 상세 조회 */
  public static class GetSupplier implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 상세**

          ## 기능
          특정 공급사의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "SUP-001",
              "name": "대한물류",
              "businessRegistrationNumber": "111-22-33333",
              "contactName": "이영희",
              "contactEmail": "lee@daehan.com",
              "contactPhone": "010-9876-5432",
              "address": "경기도 성남시 분당구 판교로 123",
              "notes": "주요 공급사",
              "active": true,
              "createdAt": "2024-01-10T09:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-10T09:00:00",
              "updatedBy": 1
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("공급사", "SUPPLIER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/suppliers - 공급사 생성 */
  public static class CreateSupplier implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 신규 등록**

          ## 기능
          새로운 공급사를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 공급사 코드 (유일값, 최대 50자) |
          | `name` | string | O | 공급사 이름 (최대 200자) |
          | `businessRegistrationNumber` | string | X | 사업자 등록번호 |
          | `contactName` | string | X | 담당자 이름 (최대 100자) |
          | `contactEmail` | string | X | 담당자 이메일 |
          | `contactPhone` | string | X | 담당자 전화번호 |
          | `address` | string | X | 주소 (최대 500자) |
          | `notes` | string | X | 비고 (최대 1000자) |

          ## 요청 예시
          ```json
          {
            "code": "SUP-002",
            "name": "한국무역",
            "businessRegistrationNumber": "222-33-44444",
            "contactName": "박민수",
            "contactEmail": "park@hankook.com",
            "contactPhone": "010-1111-2222",
            "address": "서울시 중구 을지로 100",
            "notes": null
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "code": "SUP-002",
              "name": "한국무역",
              "businessRegistrationNumber": "222-33-44444",
              "contactName": "박민수",
              "contactEmail": "park@hankook.com",
              "contactPhone": "010-1111-2222",
              "address": "서울시 중구 을지로 100",
              "notes": null,
              "active": true,
              "createdAt": "2024-01-15T11:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T11:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - code는 시스템 내 유일해야 함
          - 사업자등록번호 형식 검증 (선택 입력 시)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/suppliers/{id} - 공급사 수정 */
  public static class UpdateSupplier implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 수정**

          ## 기능
          기존 공급사의 정보를 부분 수정합니다.
          변경 이력이 자동으로 생성됩니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 공급사 이름 |
          | `businessRegistrationNumber` | string | X | 사업자 등록번호 |
          | `contactName` | string | X | 담당자 이름 |
          | `contactEmail` | string | X | 담당자 이메일 |
          | `contactPhone` | string | X | 담당자 전화번호 |
          | `address` | string | X | 주소 |
          | `notes` | string | X | 비고 |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - code는 수정 불가
          - 수정된 필드만 전송 (부분 수정 지원)
          - 변경 이력이 SupplierHistory에 자동 저장
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("공급사", "SUPPLIER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/suppliers/{id} - 공급사 삭제 */
  public static class DeleteSupplier implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 삭제**

          ## 기능
          공급사를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |

          ## 비즈니스 규칙
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 삭제된 공급사는 목록에서 조회되지 않음
          - 연관된 발주 이력은 보존됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("공급사", "SUPPLIER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/suppliers/{id}/history - 공급사 변경 이력 조회 */
  public static class GetSupplierHistory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사 변경 이력 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 상세 > 변경 이력 탭**

          ## 기능
          특정 공급사의 변경 이력을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |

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
                "supplierId": 1,
                "supplierCode": "SUP-001",
                "supplierName": "대한물류",
                "businessRegistrationNumber": "111-22-33333",
                "contactName": "이영희",
                "contactEmail": "lee@daehan.com",
                "contactPhone": "010-9876-5432",
                "address": "경기도 성남시 분당구...",
                "notes": null,
                "validFrom": "2024-01-01T00:00:00",
                "validTo": "2024-01-10T09:00:00",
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
          .addApiResponse("404", notFoundResponse("공급사", "SUPPLIER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/suppliers/{id}/products - 공급사별 공급 제품 목록 */
  public static class GetSupplierProducts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급사별 공급 제품 목록";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 상세 > 공급 제품 탭**

          ## 기능
          특정 공급사가 공급하는 제품 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |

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
                "supplierId": 1,
                "productId": 101,
                "productCode": "PROD-001",
                "productName": "제품A",
                "categoryName": "전자제품",
                "baseUnitCode": "EA",
                "supplierProductCode": "SP-A001",
                "unitPrice": 15000.00,
                "supplyUnit": "BOX",
                "minimumOrderQuantity": 100.00,
                "leadTimeDays": 3,
                "active": true,
                "notes": null,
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

          ## 용도
          - 발주 생성 시 공급사별 제품 선택
          - 공급사-제품 매핑 관리
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("공급사", "SUPPLIER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/suppliers/{id}/products - 공급 제품 매핑 */
  public static class AddSupplierProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급 제품 매핑";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 상세 > 공급 제품 추가**

          ## 기능
          공급사에 제품을 매핑합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `productId` | long | O | 제품 ID |

          ## 요청 예시
          ```json
          {
            "productId": 102
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "supplierId": 1,
              "productId": 102,
              "productCode": "PROD-002",
              "productName": "제품B",
              "categoryName": "생활용품",
              "baseUnitCode": "EA",
              "supplierProductCode": null,
              "unitPrice": null,
              "supplyUnit": null,
              "minimumOrderQuantity": null,
              "leadTimeDays": null,
              "active": true,
              "notes": null,
              "createdAt": "2024-01-15T14:30:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T14:30:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 동일 공급사-제품 매핑은 중복 불가
          - 추가 정보(단가, 리드타임 등)는 별도 수정 API 사용
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("공급사/제품", "NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/suppliers/{id}/products/{productId} - 공급 제품 매핑 해제 */
  public static class RemoveSupplierProduct implements ApiDocsProvider {

    @Override
    public String summary() {
      return "공급 제품 매핑 해제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **파트너 관리 > 공급사 관리 > 상세 > 공급 제품 삭제**

          ## 기능
          공급사-제품 매핑을 해제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 공급사 ID |
          | `productId` | long | O | 제품 ID |

          ## 비즈니스 규칙
          - 매핑 해제 시 관련 거래 이력은 보존됨
          - 진행 중인 발주가 있으면 해제 불가할 수 있음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("공급사-제품 매핑", "MAPPING_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
