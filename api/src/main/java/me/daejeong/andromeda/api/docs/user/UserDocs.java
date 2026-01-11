package me.daejeong.andromeda.api.docs.user;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 사용자 관리 API 문서 */
public final class UserDocs {

  private UserDocs() {}

  /** GET /api/v1/users - 사용자 목록 조회 */
  public static class GetUsers implements ApiDocsProvider {

    @Override
    public String summary() {
      return "사용자 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 사용자 관리** - 사용자 목록 테이블

          ## 기능
          검색 조건에 맞는 사용자 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `keyword` | string | X | 사용자명/이메일 검색 |
          | `roleId` | long | X | 역할 ID로 필터링 |
          | `departmentId` | long | X | 부서 ID로 필터링 |
          | `isActive` | boolean | X | 활성 상태 필터링 |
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
          - `createdAt` DESC (최신 생성 순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/users/{id} - 사용자 상세 조회 */
  public static class GetUser implements ApiDocsProvider {

    @Override
    public String summary() {
      return "사용자 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 사용자 관리 > 상세**

          ## 기능
          특정 사용자의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 사용자 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "username": "admin",
              "email": "admin@example.com",
              "name": "관리자",
              "phone": "010-1234-5678",
              "roleId": 1,
              "roleName": "시스템관리자",
              "departmentId": 1,
              "departmentName": "IT팀",
              "isActive": true,
              "lastLoginAt": "2024-01-15T10:30:00",
              "createdAt": "2024-01-01T00:00:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("사용자", "USER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/users - 사용자 생성 */
  public static class CreateUser implements ApiDocsProvider {

    @Override
    public String summary() {
      return "사용자 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 사용자 관리 > 신규 등록**

          ## 기능
          새로운 사용자를 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `username` | string | O | 로그인 ID (영문/숫자, 4~20자) |
          | `password` | string | O | 비밀번호 (8자 이상) |
          | `email` | string | O | 이메일 |
          | `name` | string | O | 사용자명 |
          | `phone` | string | X | 전화번호 |
          | `roleId` | long | O | 역할 ID |
          | `departmentId` | long | X | 부서 ID |

          ## 요청 예시
          ```json
          {
            "username": "newuser",
            "password": "password123!",
            "email": "newuser@example.com",
            "name": "신규사용자",
            "phone": "010-1234-5678",
            "roleId": 2,
            "departmentId": 1
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 10,
              "username": "newuser",
              "email": "newuser@example.com",
              "name": "신규사용자",
              "roleName": "일반사용자",
              "departmentName": "IT팀",
              "isActive": true,
              "createdAt": "2024-01-15T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - username은 시스템 내 유일해야 함
          - email은 시스템 내 유일해야 함
          - 비밀번호는 암호화되어 저장됨
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PUT /api/v1/users/{id} - 사용자 수정 */
  public static class UpdateUser implements ApiDocsProvider {

    @Override
    public String summary() {
      return "사용자 정보 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 사용자 관리 > 수정**

          ## 기능
          기존 사용자의 정보를 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 사용자 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `email` | string | X | 이메일 |
          | `name` | string | X | 사용자명 |
          | `phone` | string | X | 전화번호 |
          | `roleId` | long | X | 역할 ID |
          | `departmentId` | long | X | 부서 ID |
          | `isActive` | boolean | X | 활성 상태 |

          ## 주의사항
          - username은 수정 불가
          - 비밀번호 변경은 별도 API 사용 (`PUT /users/{id}/password`)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("사용자", "USER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/users/{id} - 사용자 삭제 */
  public static class DeleteUser implements ApiDocsProvider {

    @Override
    public String summary() {
      return "사용자 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 사용자 관리 > 삭제**

          ## 기능
          사용자를 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 사용자 ID |

          ## 비즈니스 규칙
          - Soft Delete로 처리됨 (실제 삭제 아님)
          - 삭제된 사용자는 목록에서 조회되지 않음
          - 복구는 DB에서 직접 처리 필요
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("사용자", "USER_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
