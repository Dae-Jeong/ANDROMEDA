package me.daejeong.andromeda.api.docs.product;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 바코드 조회 API 문서 */
public final class BarcodeDocs {

  private BarcodeDocs() {}

  /** GET /api/v1/barcodes/{barcode}/product - 바코드로 제품 조회 */
  public static class GetProductByBarcode implements ApiDocsProvider {

    @Override
    public String summary() {
      return "바코드로 제품 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **POS/모바일 > 바코드 스캔** - 바코드 스캔 후 제품 정보 조회

          ## 기능
          바코드를 스캔하여 해당 제품 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `barcode` | string | O | 바코드 값 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "PRD-001",
              "name": "노트북 A",
              "category": {
                "id": 1,
                "code": "CAT-001",
                "name": "전자제품"
              },
              "baseUnitCode": "EA",
              "baseUnitName": "개",
              "description": "고성능 노트북",
              "manufacturer": "삼성전자",
              "origin": "한국",
              "sku": "SKU-001",
              "active": true,
              "createdAt": "2024-01-01T00:00:00",
              "createdBy": 1,
              "updatedAt": "2024-01-15T10:30:00",
              "updatedBy": 1
            }
          }
          ```

          ## 사용 시나리오
          1. 입고 처리 시 바코드 스캔하여 제품 확인
          2. 출고 처리 시 바코드 스캔하여 제품 확인
          3. 재고 실사 시 바코드 스캔하여 제품 확인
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
