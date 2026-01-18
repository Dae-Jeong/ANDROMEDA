package me.daejeong.andromeda.common.fixture;

import java.util.Map;
import me.daejeong.andromeda.common.domain.notification.Notification;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationCommand;

/** 알림 테스트 픽스처 */
public class NotificationFixture {

  // ========== Entity ==========

  /** 기본 알림 엔티티 생성 */
  public static Notification notification() {
    return Notification.builder()
        .recipientId(1L)
        .type("LOW_STOCK")
        .title("재고 부족 알림")
        .message("상품 A의 재고가 최소 수량 이하로 떨어졌습니다.")
        .priority("HIGH")
        .referenceType("STOCK_LEVEL")
        .referenceId(100L)
        .referenceNumber("SL-001")
        .build();
  }

  /** 특정 수신자의 알림 생성 */
  public static Notification notification(Long recipientId) {
    return Notification.builder()
        .recipientId(recipientId)
        .type("SYSTEM")
        .title("시스템 알림")
        .message("시스템 알림 메시지입니다.")
        .priority("NORMAL")
        .build();
  }

  /** 커스텀 알림 생성 */
  public static Notification notification(Long recipientId, String type, String title) {
    return Notification.builder()
        .recipientId(recipientId)
        .type(type)
        .title(title)
        .message(title + " 내용")
        .priority("NORMAL")
        .build();
  }

  /** 발주서 승인 대기 알림 */
  public static Notification purchaseOrderPendingNotification(
      Long recipientId, Long purchaseOrderId) {
    return Notification.builder()
        .recipientId(recipientId)
        .type("PURCHASE_ORDER_PENDING")
        .title("발주서 승인 대기")
        .message("발주서가 승인 대기 중입니다.")
        .priority("HIGH")
        .referenceType("PURCHASE_ORDER")
        .referenceId(purchaseOrderId)
        .referenceNumber("PO-2024-001")
        .build();
  }

  // ========== Command ==========

  /** 알림 생성 커맨드 */
  public static CreateNotificationCommand createNotificationCommand() {
    return CreateNotificationCommand.builder()
        .type("LOW_STOCK")
        .recipientId(1L)
        .title("재고 부족 알림")
        .message("상품 A의 재고가 최소 수량 이하로 떨어졌습니다.")
        .priority("HIGH")
        .referenceType("STOCK_LEVEL")
        .referenceId(100L)
        .build();
  }

  /** 커스텀 알림 생성 커맨드 */
  public static CreateNotificationCommand createNotificationCommand(Long recipientId, String type) {
    return CreateNotificationCommand.builder()
        .type(type)
        .recipientId(recipientId)
        .title(type + " 알림")
        .message(type + " 알림 메시지입니다.")
        .priority("NORMAL")
        .build();
  }

  /** 템플릿 변수가 포함된 알림 생성 커맨드 */
  public static CreateNotificationCommand createNotificationCommandWithTemplate(
      Long recipientId, String type, Map<String, Object> templateVariables) {
    return CreateNotificationCommand.builder()
        .type(type)
        .recipientId(recipientId)
        .title(type + " 알림")
        .message(type + " 알림 메시지입니다.")
        .priority("NORMAL")
        .templateVariables(templateVariables)
        .build();
  }
}
