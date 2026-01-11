package me.daejeong.andromeda.api.docs;

import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

/**
 * API 문서 정보를 제공하는 인터페이스.
 *
 * <p>각 API 엔드포인트의 문서를 별도 클래스로 분리하여 Controller를 깔끔하게 유지합니다.
 *
 * <p>구현 예시:
 *
 * <pre>{@code
 * public class UserDocs {
 *
 *     public static class GetUsers implements ApiDocsProvider {
 *         @Override
 *         public String summary() {
 *             return "사용자 목록 조회";
 *         }
 *
 *         @Override
 *         public String description() {
 *             return """
 *                 ## 화면
 *                 **관리자 > 사용자 관리**
 *
 *                 ## 응답 예시
 *                 ```json
 *                 {"items": [...]}
 *                 ```
 *                 """;
 *         }
 *     }
 * }
 * }</pre>
 */
public interface ApiDocsProvider {

  /** API 요약 (1줄) */
  String summary();

  /** API 상세 설명 (Markdown 지원) */
  String description();

  /**
   * 추가 응답 정의 (선택사항).
   *
   * <p>기본 200 응답 외에 에러 응답 등을 정의할 때 사용합니다.
   *
   * @return ApiResponses 객체, null이면 기본 응답만 사용
   */
  default ApiResponses responses() {
    return null;
  }

  /**
   * API가 deprecated인지 여부 (선택사항).
   *
   * @return true이면 deprecated로 표시
   */
  default boolean deprecated() {
    return false;
  }

  // === 유틸리티 메서드 (구현체에서 사용) ===

  /** 500 서버 에러 응답 생성 */
  static ApiResponse serverErrorResponse() {
    return new ApiResponse()
        .description("서버 내부 오류")
        .content(
            new io.swagger.v3.oas.models.media.Content()
                .addMediaType(
                    "application/json",
                    new io.swagger.v3.oas.models.media.MediaType()
                        .example(
                            """
                            {
                              "success": false,
                              "errorCode": "INTERNAL_SERVER_ERROR",
                              "message": "서버 내부 오류가 발생했습니다."
                            }
                            """)));
  }

  /** 404 Not Found 응답 생성 */
  static ApiResponse notFoundResponse(String resource, String errorCode) {
    return new ApiResponse()
        .description(resource + "을(를) 찾을 수 없음")
        .content(
            new io.swagger.v3.oas.models.media.Content()
                .addMediaType(
                    "application/json",
                    new io.swagger.v3.oas.models.media.MediaType()
                        .example(
                            String.format(
                                """
                                {
                                  "success": false,
                                  "errorCode": "%s",
                                  "message": "%s을(를) 찾을 수 없습니다."
                                }
                                """,
                                errorCode, resource))));
  }

  /** 400 Bad Request 응답 생성 */
  static ApiResponse badRequestResponse() {
    return new ApiResponse()
        .description("잘못된 요청")
        .content(
            new io.swagger.v3.oas.models.media.Content()
                .addMediaType(
                    "application/json",
                    new io.swagger.v3.oas.models.media.MediaType()
                        .example(
                            """
                            {
                              "success": false,
                              "errorCode": "BAD_REQUEST",
                              "message": "요청 데이터가 유효하지 않습니다.",
                              "details": [...]
                            }
                            """)));
  }

  /** 401 Unauthorized 응답 생성 */
  static ApiResponse unauthorizedResponse() {
    return new ApiResponse()
        .description("인증 필요")
        .content(
            new io.swagger.v3.oas.models.media.Content()
                .addMediaType(
                    "application/json",
                    new io.swagger.v3.oas.models.media.MediaType()
                        .example(
                            """
                            {
                              "success": false,
                              "errorCode": "UNAUTHORIZED",
                              "message": "인증이 필요합니다."
                            }
                            """)));
  }

  /** 403 Forbidden 응답 생성 */
  static ApiResponse forbiddenResponse() {
    return new ApiResponse()
        .description("권한 없음")
        .content(
            new io.swagger.v3.oas.models.media.Content()
                .addMediaType(
                    "application/json",
                    new io.swagger.v3.oas.models.media.MediaType()
                        .example(
                            """
                            {
                              "success": false,
                              "errorCode": "FORBIDDEN",
                              "message": "해당 작업을 수행할 권한이 없습니다."
                            }
                            """)));
  }
}
