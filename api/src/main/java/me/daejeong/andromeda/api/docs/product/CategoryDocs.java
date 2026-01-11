package me.daejeong.andromeda.api.docs.product;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 카테고리 관리 API 문서 */
public final class CategoryDocs {

  private CategoryDocs() {}

  /** GET /api/v1/categories - 카테고리 목록 조회 */
  public static class GetCategories implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리** - 카테고리 트리 뷰

          ## 기능
          검색 조건에 맞는 카테고리 목록을 조회합니다. 계층 구조 포함.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `code` | string | X | 카테고리 코드 (부분 일치) |
          | `name` | string | X | 카테고리 이름 (부분 일치) |
          | `parentId` | long | X | 상위 카테고리 ID |
          | `rootOnly` | boolean | X | 최상위 카테고리만 조회 |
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
                "code": "CAT-001",
                "name": "전자제품",
                "parentCategoryId": null,
                "parentCategoryName": null,
                "description": "전자제품 카테고리",
                "active": true,
                "children": [
                  {
                    "id": 2,
                    "code": "CAT-002",
                    "name": "노트북",
                    "parentCategoryId": 1,
                    "parentCategoryName": "전자제품",
                    "description": "노트북 카테고리",
                    "active": true,
                    "children": []
                  }
                ],
                "createdAt": "2024-01-01T00:00:00",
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
          - `name` ASC (이름 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/categories/{id} - 카테고리 상세 조회 */
  public static class GetCategory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리 > 상세**

          ## 기능
          특정 카테고리의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 카테고리 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "CAT-001",
              "name": "전자제품",
              "parentCategoryId": null,
              "parentCategoryName": null,
              "description": "전자제품 카테고리",
              "active": true,
              "children": [],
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
          .addApiResponse("404", notFoundResponse("카테고리", "CATEGORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/categories - 카테고리 생성 */
  public static class CreateCategory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리 > 신규 등록**

          ## 기능
          새로운 카테고리를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 카테고리 코드 (유일값, 최대 50자) |
          | `name` | string | O | 카테고리 이름 (최대 100자) |
          | `parentCategoryId` | long | X | 상위 카테고리 ID (null이면 최상위) |
          | `description` | string | X | 설명 (최대 500자) |

          ## 요청 예시
          ```json
          {
            "code": "CAT-001",
            "name": "전자제품",
            "parentCategoryId": null,
            "description": "전자제품 카테고리"
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "CAT-001",
              "name": "전자제품",
              "parentCategoryId": null,
              "parentCategoryName": null,
              "description": "전자제품 카테고리",
              "active": true,
              "children": [],
              "createdAt": "2024-01-15T14:00:00",
              "createdBy": 1
            }
          }
          ```

          ## 비즈니스 규칙
          - 카테고리 코드는 시스템 내 유일해야 함
          - 상위 카테고리가 존재해야 함 (지정된 경우)
          - 계층 깊이 제한: 최대 5단계
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/categories/{id} - 카테고리 수정 */
  public static class UpdateCategory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리 > 수정**

          ## 기능
          기존 카테고리의 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 카테고리 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 카테고리 이름 (최대 100자) |
          | `parentCategoryId` | long | X | 상위 카테고리 ID |
          | `description` | string | X | 설명 (최대 500자) |
          | `active` | boolean | X | 활성 상태 |

          ## 주의사항
          - 카테고리 코드는 수정 불가
          - 순환 참조 방지: 자신 또는 하위 카테고리를 상위로 지정 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("카테고리", "CATEGORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/categories/{id} - 카테고리 삭제 */
  public static class DeleteCategory implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리 > 삭제**

          ## 기능
          카테고리를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 카테고리 ID |

          ## 비즈니스 규칙
          - 하위 카테고리가 있으면 삭제 불가
          - 해당 카테고리에 제품이 있으면 삭제 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("카테고리", "CATEGORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/categories/{id}/children - 하위 카테고리 조회 */
  public static class GetChildCategories implements ApiDocsProvider {

    @Override
    public String summary() {
      return "하위 카테고리 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리** - 트리 확장 시 하위 노드 조회

          ## 기능
          특정 카테고리의 직계 하위 카테고리 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 상위 카테고리 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 2,
                "code": "CAT-002",
                "name": "노트북",
                "parentCategoryId": 1,
                "parentCategoryName": "전자제품",
                "description": "노트북 카테고리",
                "active": true,
                "children": [],
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1
              },
              {
                "id": 3,
                "code": "CAT-003",
                "name": "스마트폰",
                "parentCategoryId": 1,
                "parentCategoryName": "전자제품",
                "description": "스마트폰 카테고리",
                "active": true,
                "children": [],
                "createdAt": "2024-01-01T00:00:00",
                "createdBy": 1
              }
            ]
          }
          ```

          ## 정렬
          - `name` ASC (이름 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("카테고리", "CATEGORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/categories/{id}/products - 카테고리별 제품 조회 */
  public static class GetCategoryProducts implements ApiDocsProvider {

    @Override
    public String summary() {
      return "카테고리별 제품 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **제품 관리 > 카테고리 관리 > 제품 목록**

          ## 기능
          특정 카테고리에 속한 제품 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 카테고리 ID |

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
                "code": "PRD-001",
                "name": "노트북 A",
                "category": {
                  "id": 1,
                  "code": "CAT-001",
                  "name": "전자제품"
                },
                "baseUnitCode": "EA",
                "baseUnitName": "개",
                "active": true,
                "createdAt": "2024-01-01T00:00:00"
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
          - `name` ASC (제품명 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("카테고리", "CATEGORY_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
