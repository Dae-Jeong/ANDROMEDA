package me.daejeong.andromeda.api.docs.user;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 역할 관리 API 문서 */
public final class RoleDocs {

  private RoleDocs() {}

  /** GET /api/v1/roles - 역할 목록 조회 */
  public static class GetRoles implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리** - 역할 목록 테이블

          ## 기능
          검색 조건에 맞는 역할 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `code` | string | X | 역할 코드 검색 |
          | `name` | string | X | 역할명 검색 |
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
                "code": "ADMIN",
                "name": "시스템관리자",
                "description": "시스템 전체 권한을 가진 관리자",
                "isActive": true,
                "isSystem": true,
                "userCount": 2,
                "permissionCount": 50,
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

  /** GET /api/v1/roles/{id} - 역할 상세 조회 */
  public static class GetRole implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 상세**

          ## 기능
          특정 역할의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 역할 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "code": "ADMIN",
              "name": "시스템관리자",
              "description": "시스템 전체 권한을 가진 관리자",
              "isActive": true,
              "isSystem": true,
              "userCount": 2,
              "permissionCount": 50,
              "createdAt": "2024-01-01T00:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("역할", "ROLE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/roles - 역할 생성 */
  public static class CreateRole implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 신규 등록**

          ## 기능
          새로운 역할을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `code` | string | O | 역할 코드 (영문/숫자, 2~20자) |
          | `name` | string | O | 역할명 |
          | `description` | string | X | 역할 설명 |
          | `permissionIds` | long[] | X | 부여할 권한 ID 목록 |

          ## 요청 예시
          ```json
          {
            "code": "WAREHOUSE_MANAGER",
            "name": "창고관리자",
            "description": "창고 운영 및 재고 관리 권한",
            "permissionIds": [10, 11, 12, 20, 21]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 10,
              "code": "WAREHOUSE_MANAGER",
              "name": "창고관리자",
              "description": "창고 운영 및 재고 관리 권한",
              "isActive": true,
              "isSystem": false,
              "userCount": 0,
              "permissionCount": 5,
              "createdAt": "2024-01-15T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - code는 시스템 내 유일해야 함
          - 시스템 예약 역할 코드(ADMIN, USER 등)는 사용 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/roles/{id} - 역할 수정 */
  public static class UpdateRole implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 수정**

          ## 기능
          기존 역할의 정보를 부분 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 역할 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `name` | string | X | 역할명 |
          | `description` | string | X | 역할 설명 |
          | `isActive` | boolean | X | 활성 상태 |

          ## 주의사항
          - code는 수정 불가
          - 시스템 역할(isSystem=true)은 비활성화 불가
          - 권한 변경은 별도 API 사용 (`PUT /roles/{id}/permissions`)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("역할", "ROLE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/roles/{id} - 역할 삭제 */
  public static class DeleteRole implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 삭제**

          ## 기능
          역할을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 역할 ID |

          ## 비즈니스 규칙
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 시스템 역할(isSystem=true)은 삭제 불가
          - 해당 역할을 가진 사용자가 있으면 삭제 불가
          - 삭제된 역할은 목록에서 조회되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("역할", "ROLE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/roles/{id}/permissions - 역할별 권한 조회 */
  public static class GetRolePermissions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할별 권한 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 권한 설정**

          ## 기능
          특정 역할에 부여된 권한 목록을 도메인별로 그룹화하여 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 역할 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "USER": ["USER_READ", "USER_CREATE", "USER_UPDATE"],
              "INVENTORY": ["INVENTORY_READ", "INVENTORY_UPDATE"],
              "WAREHOUSE": ["WAREHOUSE_READ"]
            }
          }
          ```

          ## 비즈니스 규칙
          - 도메인을 key로, 권한 코드 배열을 value로 반환
          - 권한이 없는 도메인은 응답에 포함되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("역할", "ROLE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PUT /api/v1/roles/{id}/permissions - 역할별 권한 전체 교체 */
  public static class UpdateRolePermissions implements ApiDocsProvider {

    @Override
    public String summary() {
      return "역할별 권한 전체 교체";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 역할 관리 > 권한 설정 > 저장**

          ## 기능
          특정 역할의 권한을 전체 교체합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 역할 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `permissionIds` | long[] | O | 부여할 권한 ID 목록 |

          ## 요청 예시
          ```json
          {
            "permissionIds": [1, 2, 3, 10, 11, 12, 20, 21]
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 5,
              "code": "WAREHOUSE_MANAGER",
              "name": "창고관리자",
              "description": "창고 운영 및 재고 관리 권한",
              "isActive": true,
              "isSystem": false,
              "userCount": 3,
              "permissionCount": 8,
              "createdAt": "2024-01-01T00:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 기존 권한은 모두 삭제 후 새로운 권한으로 교체
          - 빈 배열 전송 시 모든 권한 제거
          - 시스템 역할(isSystem=true)의 권한도 수정 가능
          - 권한 변경은 즉시 반영되며, 해당 역할을 가진 사용자의 권한도 변경됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("역할", "ROLE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
