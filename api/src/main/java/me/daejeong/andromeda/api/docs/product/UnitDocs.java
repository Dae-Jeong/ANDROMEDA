package me.daejeong.andromeda.api.docs.product;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 단위 관리 API 문서 */
public final class UnitDocs {

  private UnitDocs() {}

  /** GET /api/v1/units - 단위 목록 조회 */
  public static class GetUnits implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 단위 관리** - 단위 목록 테이블

          ## 기능
          시스템에 등록된 측정 단위 목록을 조회합니다.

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
                "code": "EA",
                "name": "개",
                "allowDecimal": false,
                "description": "낱개 단위",
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              },
              {
                "code": "BOX",
                "name": "박스",
                "allowDecimal": false,
                "description": "박스 단위",
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              },
              {
                "code": "KG",
                "name": "킬로그램",
                "allowDecimal": true,
                "description": "무게 단위",
                "active": true,
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1,
                "updatedAt": "2024-01-15T10:30:00",
                "updatedBy": 1
              }
            ],
            "pagination": {
              "nextCursor": "eyJjb2RlIjoiS0cifQ==",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 정렬
          - `code` ASC (코드 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/units/{unitCode} - 단위 상세 조회 */
  public static class GetUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 단위 관리 > 상세**

          ## 기능
          특정 단위의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `unitCode` | string | O | 단위 코드 |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "code": "EA",
              "name": "개",
              "allowDecimal": false,
              "description": "낱개 단위",
              "active": true,
              "createdAt": "2024-01-01T00:00:00",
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
          .addApiResponse("404", notFoundResponse("단위", "UNIT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/units - 단위 생성 */
  public static class CreateUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 단위 관리 > 신규 등록**

          ## 기능
          새로운 측정 단위를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 단위 코드 (유일값, 예: EA, BOX, KG) |
          | `name` | string | O | 단위 이름 (최대 50자, 예: 개, 박스, 킬로그램) |
          | `allowDecimal` | boolean | O | 소수점 허용 여부 |
          | `description` | string | X | 설명 (최대 500자) |

          ## 요청 예시
          ```json
          {
            "code": "LITER",
            "name": "리터",
            "allowDecimal": true,
            "description": "액체 용량 단위"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "code": "LITER",
              "name": "리터",
              "allowDecimal": true,
              "description": "액체 용량 단위",
              "active": true,
              "createdAt": "2024-01-15T14:00:00",
              "createdBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 단위 코드는 시스템 내 유일해야 함
          - 단위 코드는 대문자 영문과 숫자만 허용
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/units/{unitCode} - 단위 수정 */
  public static class UpdateUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 단위 관리 > 수정**

          ## 기능
          기존 단위의 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `unitCode` | string | O | 단위 코드 |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 단위 이름 (최대 50자) |
          | `allowDecimal` | boolean | X | 소수점 허용 여부 |
          | `description` | string | X | 설명 (최대 500자) |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - 단위 코드는 수정 불가
          - 이미 사용 중인 단위의 소수점 허용 여부 변경 시 주의 필요
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("단위", "UNIT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/units/{unitCode} - 단위 삭제 */
  public static class DeleteUnit implements ApiDocsProvider {

    @Override
    public String summary() {
      return "단위 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 단위 관리 > 삭제**

          ## 기능
          단위를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `unitCode` | string | O | 단위 코드 |

          ## 비즈니스 규칙
          - 제품에서 사용 중인 단위는 삭제 불가
          - 재고 기록에서 사용 중인 단위는 삭제 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("단위", "UNIT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
