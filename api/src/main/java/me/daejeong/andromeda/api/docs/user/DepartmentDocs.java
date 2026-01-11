package me.daejeong.andromeda.api.docs.user;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 부서 관리 API 문서 */
public final class DepartmentDocs {

  private DepartmentDocs() {}

  /** GET /api/v1/departments - 부서 목록 조회 */
  public static class GetDepartments implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부서 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리** - 부서 목록/트리

          ## 기능
          검색 조건에 맞는 부서 목록을 계층 구조로 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `code` | string | X | 부서 코드 검색 |
          | `name` | string | X | 부서명 검색 |
          | `parentId` | long | X | 상위 부서 ID로 필터링 |
          | `rootOnly` | boolean | X | 최상위 부서만 조회 (기본값: false) |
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
                "code": "IT",
                "name": "IT팀",
                "parentId": null,
                "parentName": null,
                "level": 0,
                "path": "/IT",
                "sortOrder": 1,
                "isActive": true,
                "childCount": 3,
                "userCount": 10,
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
          - `sortOrder` ASC, `name` ASC
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/departments/{id} - 부서 상세 조회 */
  public static class GetDepartment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부서 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리 > 상세**

          ## 기능
          특정 부서의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 부서 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "IT",
              "name": "IT팀",
              "parentId": null,
              "parentName": null,
              "level": 0,
              "path": "/IT",
              "sortOrder": 1,
              "isActive": true,
              "childCount": 3,
              "userCount": 10,
              "createdAt": "2024-01-01T00:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("부서", "DEPARTMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/departments - 부서 생성 */
  public static class CreateDepartment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부서 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리 > 신규 등록**

          ## 기능
          새로운 부서를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 부서 코드 (영문/숫자, 2~20자) |
          | `name` | string | O | 부서명 |
          | `parentId` | long | X | 상위 부서 ID (null이면 최상위) |
          | `sortOrder` | int | X | 정렬 순서 (기본값: 0) |

          ## 요청 예시
          ```json
          {
            "code": "IT-DEV",
            "name": "개발팀",
            "parentId": 1,
            "sortOrder": 1
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 10,
              "code": "IT-DEV",
              "name": "개발팀",
              "parentId": 1,
              "parentName": "IT팀",
              "level": 1,
              "path": "/IT/IT-DEV",
              "sortOrder": 1,
              "isActive": true,
              "childCount": 0,
              "userCount": 0,
              "createdAt": "2024-01-15T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - code는 시스템 내 유일해야 함
          - 계층은 최대 5단계까지 허용
          - parentId가 없으면 최상위 부서로 생성
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("상위 부서", "PARENT_DEPARTMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/departments/{id} - 부서 수정 */
  public static class UpdateDepartment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부서 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리 > 수정**

          ## 기능
          기존 부서의 정보를 부분 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 부서 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 부서명 |
          | `parentId` | long | X | 상위 부서 ID |
          | `sortOrder` | int | X | 정렬 순서 |
          | `isActive` | boolean | X | 활성 상태 |

          ## 주의사항
          - code는 수정 불가
          - 상위 부서 변경 시 하위 부서의 path도 함께 변경됨
          - 자기 자신을 상위 부서로 지정 불가
          - 순환 참조 불가 (하위 부서를 상위로 지정 불가)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("부서", "DEPARTMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/departments/{id} - 부서 삭제 */
  public static class DeleteDepartment implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부서 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리 > 삭제**

          ## 기능
          부서를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 부서 ID |

          ## 비즈니스 규칙
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 하위 부서가 있으면 삭제 불가
          - 소속 사용자가 있으면 삭제 불가
          - 삭제된 부서는 목록에서 조회되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("부서", "DEPARTMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/departments/{id}/children - 하위 부서 조회 */
  public static class GetChildDepartments implements ApiDocsProvider {

    @Override
    public String summary() {
      return "하위 부서 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리** - 트리 확장 시

          ## 기능
          특정 부서의 직계 하위 부서 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 상위 부서 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 2,
                "code": "IT-DEV",
                "name": "개발팀",
                "parentId": 1,
                "parentName": "IT팀",
                "level": 1,
                "path": "/IT/IT-DEV",
                "sortOrder": 1,
                "isActive": true,
                "childCount": 2,
                "userCount": 5,
                "createdAt": "2024-01-01T00:00:00"
              },
              {
                "id": 3,
                "code": "IT-OPS",
                "name": "운영팀",
                "parentId": 1,
                "parentName": "IT팀",
                "level": 1,
                "path": "/IT/IT-OPS",
                "sortOrder": 2,
                "isActive": true,
                "childCount": 0,
                "userCount": 3,
                "createdAt": "2024-01-01T00:00:00"
              }
            ]
          }
          ```

          ## 정렬
          - `sortOrder` ASC, `name` ASC
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("부서", "DEPARTMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/departments/{id}/users - 부서 소속 사용자 조회 */
  public static class GetDepartmentUsers implements ApiDocsProvider {

    @Override
    public String summary() {
      return "부서 소속 사용자 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 부서 관리 > 소속 사용자**

          ## 기능
          특정 부서에 소속된 사용자 목록을 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 부서 ID |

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
                "username": "admin",
                "email": "admin@example.com",
                "name": "관리자",
                "roleName": "시스템관리자",
                "departmentName": "IT팀",
                "isActive": true,
                "lastLoginAt": "2024-01-15T10:30:00"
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
          - `name` ASC
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("부서", "DEPARTMENT_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
