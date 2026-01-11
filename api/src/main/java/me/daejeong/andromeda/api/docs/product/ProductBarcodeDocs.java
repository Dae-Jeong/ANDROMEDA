package me.daejeong.andromeda.api.docs.product;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 제품 바코드 관리 API 문서 */
public final class ProductBarcodeDocs {

  private ProductBarcodeDocs() {}

  /** GET /api/v1/products/{productId}/barcodes - 제품별 바코드 목록 조회 */
  public static class GetBarcodes implements ApiDocsProvider {

    @Override
    public String summary() {
      return "제품별 바코드 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 바코드 탭**

          ## 기능
          특정 제품에 등록된 바코드 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "productId": 1,
                "barcode": "8801234567890",
                "barcodeType": "EAN13",
                "isPrimary": true,
                "description": "주 바코드",
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              },
              {
                "id": 2,
                "productId": 1,
                "barcode": "ABC123456",
                "barcodeType": "CODE128",
                "isPrimary": false,
                "description": "내부 관리용 바코드",
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              }
            ]
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/products/{productId}/barcodes - 바코드 등록 */
  public static class CreateBarcode implements ApiDocsProvider {

    @Override
    public String summary() {
      return "바코드 등록";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 바코드 탭 > 바코드 추가**

          ## 기능
          제품에 새로운 바코드를 등록합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `barcode` | string | O | 바코드 값 (유일값, 최대 100자) |
          | `barcodeType` | string | O | 바코드 타입 (최대 20자, 예: EAN13, CODE128, QR) |
          | `isPrimary` | boolean | O | 주 바코드 여부 |
          | `description` | string | X | 바코드 설명 (최대 500자) |

          ## 요청 예시
          ```json
          {
            "barcode": "8801234567890",
            "barcodeType": "EAN13",
            "isPrimary": true,
            "description": "주 바코드"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 1,
              "barcode": "8801234567890",
              "barcodeType": "EAN13",
              "isPrimary": true,
              "description": "주 바코드",
              "active": true,
              "createdAt": "2024-01-15T14:00:00",
              "createdBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 바코드 값은 시스템 내 유일해야 함 (다른 제품의 바코드와 중복 불가)
          - isPrimary가 true이면 기존 주 바코드는 해제됨
          - 지원 바코드 타입: EAN13, EAN8, UPC, CODE128, CODE39, QR
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("제품", "PRODUCT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/products/{productId}/barcodes/{barcodeId} - 바코드 수정 */
  public static class UpdateBarcode implements ApiDocsProvider {

    @Override
    public String summary() {
      return "바코드 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 바코드 탭 > 바코드 수정**

          ## 기능
          바코드 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `barcodeId` | long | O | 바코드 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `barcode` | string | X | 바코드 값 (최대 100자) |
          | `barcodeType` | string | X | 바코드 타입 (최대 20자) |
          | `isPrimary` | boolean | X | 주 바코드 여부 |
          | `description` | string | X | 바코드 설명 (최대 500자) |
          | `active` | boolean | X | 활성 상태 |

          ## 요청 예시
          ```json
          {
            "description": "박스 바코드",
            "isPrimary": false
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "productId": 1,
              "barcode": "8801234567890",
              "barcodeType": "EAN13",
              "isPrimary": false,
              "description": "박스 바코드",
              "active": true,
              "updatedAt": "2024-01-15T15:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 주의사항
          - 바코드 값 변경 시 유일성 검증 수행
          - 주 바코드 해제 시 다른 바코드가 자동으로 주 바코드가 되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("바코드", "BARCODE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/products/{productId}/barcodes/{barcodeId} - 바코드 삭제 */
  public static class DeleteBarcode implements ApiDocsProvider {

    @Override
    public String summary() {
      return "바코드 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 바코드 탭 > 바코드 삭제**

          ## 기능
          바코드를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `barcodeId` | long | O | 바코드 ID |

          ## 비즈니스 규칙
          - 주 바코드 삭제 시 다른 바코드가 자동으로 주 바코드가 되지 않음
          - 제품에 최소 1개의 바코드는 유지해야 함 (선택적 규칙)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("바코드", "BARCODE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/products/{productId}/barcodes/{barcodeId}/set-primary - 주 바코드 설정 */
  public static class SetPrimaryBarcode implements ApiDocsProvider {

    @Override
    public String summary() {
      return "주 바코드 설정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 제품 상세 > 바코드 탭 > 주 바코드 설정**

          ## 기능
          특정 바코드를 주 바코드로 설정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `productId` | long | O | 제품 ID |
          | `barcodeId` | long | O | 바코드 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 2,
              "productId": 1,
              "barcode": "ABC123456",
              "barcodeType": "CODE128",
              "isPrimary": true,
              "description": "내부 관리용 바코드",
              "active": true,
              "updatedAt": "2024-01-15T15:00:00",
              "updatedBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 기존 주 바코드는 자동으로 해제됨
          - 비활성 바코드는 주 바코드로 설정 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("바코드", "BARCODE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
