package me.daejeong.andromeda.api.docs.notification;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 알림 관리 API 문서 */
public final class NotificationDocs {

  private NotificationDocs() {}

  /** GET /api/v1/notifications - 알림 목록 조회 */
  public static class GetNotifications implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **헤더 > 알림 아이콘** - 알림 드롭다운 목록

          ## 기능
          현재 사용자의 알림 목록을 조회합니다.

          ## Query Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `type` | string | X | 알림 유형 필터 |
          | `isRead` | boolean | X | 읽음 상태 필터 |
          | `cursor` | string | X | 페이지네이션 커서 |
          | `limit` | int | X | 조회 개수 (기본값: 20) |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1001,
                "type": "LOW_STOCK",
                "title": "재고 부족 알림",
                "message": "상품 A의 재고가 안전재고 미만입니다. (현재: 5개)",
                "isRead": false,
                "targetType": "PRODUCT",
                "targetId": 123,
                "targetUrl": "/products/123",
                "createdAt": "2024-01-15T10:30:00"
              },
              {
                "id": 1000,
                "type": "ORDER_COMPLETED",
                "title": "주문 완료",
                "message": "주문 #ORD-2024-0150이 완료되었습니다.",
                "isRead": true,
                "targetType": "ORDER",
                "targetId": 150,
                "targetUrl": "/orders/150",
                "createdAt": "2024-01-15T09:45:00"
              }
            ],
            "pagination": {
              "nextCursor": "eyJpZCI6OTk5fQ==",
              "hasMore": true,
              "limit": 20
            }
          }
          ```

          ## 정렬
          - `createdAt` DESC (최신순)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/notifications/{id} - 알림 상세 조회 */
  public static class GetNotification implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 상세 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **알림 상세** 페이지

          ## 기능
          특정 알림의 상세 정보를 조회합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 알림 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1001,
              "type": "LOW_STOCK",
              "title": "재고 부족 알림",
              "message": "상품 A의 재고가 안전재고 미만입니다. (현재: 5개)",
              "isRead": false,
              "targetType": "PRODUCT",
              "targetId": 123,
              "targetUrl": "/products/123",
              "metadata": {
                "productName": "상품 A",
                "currentStock": 5,
                "safetyStock": 20
              },
              "createdAt": "2024-01-15T10:30:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("알림", "NOTIFICATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/notifications/unread-count - 읽지 않은 알림 개수 조회 */
  public static class GetUnreadCount implements ApiDocsProvider {

    @Override
    public String summary() {
      return "읽지 않은 알림 개수 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **헤더 > 알림 아이콘** - 배지 숫자

          ## 기능
          현재 사용자의 읽지 않은 알림 개수를 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "unreadCount": 5,
              "byType": {
                "LOW_STOCK": 2,
                "ORDER_COMPLETED": 1,
                "EXPIRING_SOON": 2
              }
            }
          }
          ```

          ## 비즈니스 규칙
          - 실시간 알림 기능 활성화 시 WebSocket으로 업데이트
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/notifications/{id}/read - 알림 읽음 처리 */
  public static class MarkAsRead implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 읽음 처리";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **알림 목록** - 알림 클릭 시

          ## 기능
          특정 알림을 읽음 상태로 변경합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 알림 ID |

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1001,
              "type": "LOW_STOCK",
              "title": "재고 부족 알림",
              "message": "상품 A의 재고가 안전재고 미만입니다.",
              "isRead": true,
              "readAt": "2024-01-15T10:35:00",
              "createdAt": "2024-01-15T10:30:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("알림", "NOTIFICATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/notifications/read-all - 전체 알림 읽음 처리 */
  public static class MarkAllAsRead implements ApiDocsProvider {

    @Override
    public String summary() {
      return "전체 알림 읽음 처리";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **알림 목록** - "모두 읽음" 버튼

          ## 기능
          현재 사용자의 모든 읽지 않은 알림을 읽음 상태로 변경합니다.

          ## 응답
          - 성공 시 204 No Content 반환

          ## 비즈니스 규칙
          - 이미 읽은 알림은 무시됨
          - 벌크 업데이트로 처리
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/notifications/{id} - 알림 삭제 */
  public static class DeleteNotification implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **알림 목록** - 알림 삭제 버튼

          ## 기능
          특정 알림을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `id` | long | O | 알림 ID |

          ## 응답
          - 성공 시 204 No Content 반환

          ## 비즈니스 규칙
          - Soft Delete로 처리됨
          - 삭제된 알림은 목록에서 조회되지 않음
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("알림", "NOTIFICATION_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
