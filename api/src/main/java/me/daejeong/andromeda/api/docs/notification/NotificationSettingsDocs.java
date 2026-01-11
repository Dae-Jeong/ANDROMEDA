package me.daejeong.andromeda.api.docs.notification;

import static me.daejeong.andromeda.api.docs.ApiDocsProvider.*;

import io.swagger.v3.oas.models.responses.ApiResponses;
import me.daejeong.andromeda.api.docs.ApiDocsProvider;

/** 알림 설정 관리 API 문서 */
public final class NotificationSettingsDocs {

  private NotificationSettingsDocs() {}

  /** GET /api/v1/notification-settings - 알림 설정 조회 */
  public static class GetNotificationSettings implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 설정 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 알림 설정** 페이지

          ## 기능
          현재 사용자의 알림 설정을 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "userId": 1,
              "emailEnabled": true,
              "pushEnabled": true,
              "smsEnabled": false,
              "settings": [
                {
                  "type": "LOW_STOCK",
                  "typeName": "재고 부족",
                  "emailEnabled": true,
                  "pushEnabled": true,
                  "smsEnabled": false
                },
                {
                  "type": "ORDER_COMPLETED",
                  "typeName": "주문 완료",
                  "emailEnabled": false,
                  "pushEnabled": true,
                  "smsEnabled": false
                },
                {
                  "type": "EXPIRING_SOON",
                  "typeName": "유통기한 임박",
                  "emailEnabled": true,
                  "pushEnabled": true,
                  "smsEnabled": true
                }
              ],
              "quietHours": {
                "enabled": true,
                "startTime": "22:00",
                "endTime": "08:00"
              },
              "updatedAt": "2024-01-10T14:00:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 신규 사용자는 기본 설정 적용
          - 조용한 시간 설정 시 해당 시간에는 푸시 알림 발송 안함
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** PUT /api/v1/notification-settings - 알림 설정 전체 교체 */
  public static class UpdateNotificationSettings implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 설정 전체 교체";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 알림 설정** - 저장 버튼

          ## 기능
          현재 사용자의 알림 설정을 전체 교체합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `emailEnabled` | boolean | O | 이메일 알림 전체 활성화 |
          | `pushEnabled` | boolean | O | 푸시 알림 전체 활성화 |
          | `smsEnabled` | boolean | O | SMS 알림 전체 활성화 |
          | `settings` | array | O | 알림 유형별 설정 |
          | `quietHours` | object | X | 조용한 시간 설정 |

          ## 요청 예시
          ```json
          {
            "emailEnabled": true,
            "pushEnabled": true,
            "smsEnabled": false,
            "settings": [
              {
                "type": "LOW_STOCK",
                "emailEnabled": true,
                "pushEnabled": true,
                "smsEnabled": false
              },
              {
                "type": "ORDER_COMPLETED",
                "emailEnabled": false,
                "pushEnabled": true,
                "smsEnabled": false
              }
            ],
            "quietHours": {
              "enabled": true,
              "startTime": "22:00",
              "endTime": "08:00"
            }
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "userId": 1,
              "emailEnabled": true,
              "pushEnabled": true,
              "smsEnabled": false,
              "settings": [...],
              "quietHours": {...},
              "updatedAt": "2024-01-15T10:30:00"
            }
          }
          ```
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/notification-settings/types - 알림 타입 목록 조회 */
  public static class GetNotificationTypes implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 타입 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **설정 > 알림 설정** - 알림 유형 선택

          ## 기능
          시스템에서 지원하는 알림 타입 목록을 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "type": "LOW_STOCK",
                "name": "재고 부족",
                "description": "재고가 안전재고 미만일 때 알림",
                "category": "INVENTORY",
                "supportedChannels": ["EMAIL", "PUSH", "SMS"]
              },
              {
                "type": "ORDER_COMPLETED",
                "name": "주문 완료",
                "description": "주문이 완료되었을 때 알림",
                "category": "ORDER",
                "supportedChannels": ["EMAIL", "PUSH"]
              },
              {
                "type": "EXPIRING_SOON",
                "name": "유통기한 임박",
                "description": "상품 유통기한이 임박했을 때 알림",
                "category": "INVENTORY",
                "supportedChannels": ["EMAIL", "PUSH", "SMS"]
              },
              {
                "type": "PURCHASE_APPROVED",
                "name": "구매 승인",
                "description": "구매 요청이 승인되었을 때 알림",
                "category": "PURCHASE",
                "supportedChannels": ["EMAIL", "PUSH"]
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 카테고리: INVENTORY, ORDER, PURCHASE, SYSTEM
          - 채널: EMAIL, PUSH, SMS
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** GET /api/v1/notification-settings/templates - 알림 템플릿 목록 조회 */
  public static class GetNotificationTemplates implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 템플릿 목록 조회";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 알림 템플릿 관리** 페이지

          ## 기능
          알림 템플릿 목록을 조회합니다.

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": [
              {
                "id": 1,
                "type": "LOW_STOCK",
                "typeName": "재고 부족",
                "channel": "EMAIL",
                "subject": "[재고 알림] {{productName}} 재고 부족",
                "body": "{{productName}}의 재고가 안전재고 미만입니다.\\n현재 재고: {{currentStock}}개\\n안전 재고: {{safetyStock}}개",
                "variables": ["productName", "currentStock", "safetyStock"],
                "isActive": true,
                "createdAt": "2024-01-01T00:00:00",
                "updatedAt": "2024-01-10T14:00:00"
              },
              {
                "id": 2,
                "type": "LOW_STOCK",
                "typeName": "재고 부족",
                "channel": "PUSH",
                "subject": null,
                "body": "{{productName}} 재고 부족 (현재: {{currentStock}}개)",
                "variables": ["productName", "currentStock"],
                "isActive": true,
                "createdAt": "2024-01-01T00:00:00",
                "updatedAt": "2024-01-10T14:00:00"
              }
            ]
          }
          ```

          ## 비즈니스 규칙
          - 템플릿은 알림 타입 + 채널별로 관리
          - 변수는 {{variableName}} 형식으로 사용
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses().addApiResponse("500", serverErrorResponse());
    }
  }

  /** POST /api/v1/notification-settings/templates - 알림 템플릿 생성 */
  public static class CreateNotificationTemplate implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 템플릿 생성";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 알림 템플릿 관리 > 신규 등록**

          ## 기능
          새로운 알림 템플릿을 생성합니다.

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `type` | string | O | 알림 타입 |
          | `channel` | string | O | 알림 채널 (EMAIL/PUSH/SMS) |
          | `subject` | string | X | 제목 (EMAIL만 해당) |
          | `body` | string | O | 본문 템플릿 |
          | `isActive` | boolean | X | 활성 상태 (기본값: true) |

          ## 요청 예시
          ```json
          {
            "type": "ORDER_SHIPPED",
            "channel": "EMAIL",
            "subject": "[배송 알림] 주문 {{orderNumber}} 배송 시작",
            "body": "주문하신 상품이 배송 시작되었습니다.\\n\\n주문번호: {{orderNumber}}\\n배송업체: {{carrier}}\\n송장번호: {{trackingNumber}}",
            "isActive": true
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 10,
              "type": "ORDER_SHIPPED",
              "typeName": "배송 시작",
              "channel": "EMAIL",
              "subject": "[배송 알림] 주문 {{orderNumber}} 배송 시작",
              "body": "주문하신 상품이 배송 시작되었습니다.\\n\\n주문번호: {{orderNumber}}\\n배송업체: {{carrier}}\\n송장번호: {{trackingNumber}}",
              "variables": ["orderNumber", "carrier", "trackingNumber"],
              "isActive": true,
              "createdAt": "2024-01-15T10:30:00",
              "updatedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - 동일 타입+채널 조합은 중복 생성 불가
          - 변수는 본문에서 자동 추출
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** PATCH /api/v1/notification-settings/templates/{templateId} - 알림 템플릿 수정 */
  public static class UpdateNotificationTemplate implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 템플릿 수정";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 알림 템플릿 관리 > 수정**

          ## 기능
          기존 알림 템플릿을 수정합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `templateId` | long | O | 템플릿 ID |

          ## Request Body
          | 필드 | 타입 | 필수 | 설명 |
          |------|------|------|------|
          | `subject` | string | X | 제목 (EMAIL만 해당) |
          | `body` | string | X | 본문 템플릿 |
          | `isActive` | boolean | X | 활성 상태 |

          ## 요청 예시
          ```json
          {
            "body": "{{productName}} 재고가 부족합니다.\\n현재: {{currentStock}}개, 안전재고: {{safetyStock}}개\\n즉시 발주해주세요.",
            "isActive": true
          }
          ```

          ## 응답 예시
          ```json
          {
            "success": true,
            "data": {
              "id": 1,
              "type": "LOW_STOCK",
              "typeName": "재고 부족",
              "channel": "PUSH",
              "subject": null,
              "body": "{{productName}} 재고가 부족합니다.\\n현재: {{currentStock}}개, 안전재고: {{safetyStock}}개\\n즉시 발주해주세요.",
              "variables": ["productName", "currentStock", "safetyStock"],
              "isActive": true,
              "createdAt": "2024-01-01T00:00:00",
              "updatedAt": "2024-01-15T10:30:00"
            }
          }
          ```

          ## 비즈니스 규칙
          - type, channel은 수정 불가
          - 부분 업데이트 지원 (PATCH)
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("400", badRequestResponse())
          .addApiResponse("404", notFoundResponse("알림 템플릿", "NOTIFICATION_TEMPLATE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }

  /** DELETE /api/v1/notification-settings/templates/{templateId} - 알림 템플릿 삭제 */
  public static class DeleteNotificationTemplate implements ApiDocsProvider {

    @Override
    public String summary() {
      return "알림 템플릿 삭제";
    }

    @Override
    public String description() {
      return """
          ## 화면
          **관리자 > 알림 템플릿 관리 > 삭제**

          ## 기능
          알림 템플릿을 삭제합니다.

          ## Path Parameters
          | 파라미터 | 타입 | 필수 | 설명 |
          |---------|------|------|------|
          | `templateId` | long | O | 템플릿 ID |

          ## 응답
          - 성공 시 204 No Content 반환

          ## 비즈니스 규칙
          - Soft Delete로 처리됨
          - 삭제된 템플릿은 더 이상 알림 발송에 사용되지 않음
          - 기본 템플릿(시스템 생성)은 삭제 불가
          """;
    }

    @Override
    public ApiResponses responses() {
      return new ApiResponses()
          .addApiResponse("404", notFoundResponse("알림 템플릿", "NOTIFICATION_TEMPLATE_NOT_FOUND"))
          .addApiResponse("500", serverErrorResponse());
    }
  }
}
