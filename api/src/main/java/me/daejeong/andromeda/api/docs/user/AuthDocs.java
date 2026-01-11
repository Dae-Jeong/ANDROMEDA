package me.daejeong.andromeda.api.docs.user;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 인증 API 문서 */
public final class AuthDocs {

  private AuthDocs() {}

  /** POST /api/v1/auth/login - 로그인 */
  public static class Login implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로그인";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **로그인 페이지**

          ## 기능
          사용자 인증 후 Access Token과 Refresh Token을 발급합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `loginId` | string | O | 로그인 ID (사용자명 또는 이메일) |
          | `password` | string | O | 비밀번호 |
          | `forceLogout` | boolean | X | 기존 세션 강제 종료 여부 (기본값: false) |

          ## 요청 예시
          ```json
          {
            "loginId": "admin",
            "password": "password123!",
            "forceLogout": false
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
              "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
              "expiresIn": 3600,
              "user": {
                "id": 1,
                "username": "admin",
                "email": "admin@example.com",
                "name": "관리자",
                "roleName": "시스템관리자",
                "departmentName": "IT팀"
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 5회 연속 로그인 실패 시 계정 잠금 (30분)
          - forceLogout=true 시 기존 세션 모두 종료
          - Access Token 만료: 1시간
          - Refresh Token 만료: 7일
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("401", unauthorizedResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/auth/logout - 로그아웃 */
  public static class Logout implements ApiDocsProvider {

    @Override
    public String summary() {
      return "로그아웃";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **헤더 > 사용자 메뉴 > 로그아웃**

          ## 기능
          현재 세션의 토큰을 무효화합니다.

          ## 인증
          - Authorization 헤더에 유효한 Access Token 필요

          ## 비즈니스 규칙
          - 로그아웃 시 현재 세션의 Refresh Token 무효화
          - Access Token은 블랙리스트에 등록되어 재사용 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("401", unauthorizedResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/auth/refresh - 토큰 갱신 */
  public static class Refresh implements ApiDocsProvider {

    @Override
    public String summary() {
      return "토큰 갱신";
    }

    @Override
    public String description() {
      return """
          ## 기능
          Refresh Token을 사용하여 새로운 Access Token을 발급합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `refreshToken` | string | O | Refresh Token |

          ## 요청 예시
          ```json
          {
            "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
              "expiresIn": 3600
            }
          }
          ```

          ## 비즈니스 규칙
          - Refresh Token이 만료되면 재로그인 필요
          - 갱신 시 새로운 Access Token만 발급 (Refresh Token은 유지)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("401", unauthorizedResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/auth/me - 현재 로그인 사용자 정보 조회 */
  public static class GetMe implements ApiDocsProvider {

    @Override
    public String summary() {
      return "현재 로그인 사용자 정보 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **헤더 > 사용자 프로필**, **마이페이지**

          ## 기능
          Access Token에서 추출한 현재 로그인 사용자 정보를 반환합니다.

          ## 인증
          - Authorization 헤더에 유효한 Access Token 필요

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
          .addApiResponse("401", unauthorizedResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
