package me.daejeong.andromeda.common.fixture;

import me.daejeong.andromeda.common.domain.notification.NotificationTemplate;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationTemplateCommand;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationTemplateCommand;

/** 알림 템플릿 테스트 픽스처 */
public class NotificationTemplateFixture {

  // ========== Entity ==========

  /** 기본 알림 템플릿 엔티티 생성 */
  public static NotificationTemplate notificationTemplate() {
    return NotificationTemplate.builder()
        .type("LOW_STOCK")
        .titleTemplate("재고 부족 알림: ${productName}")
        .messageTemplate("${productName} 상품의 재고가 ${currentStock}개로 최소 수량(${minStock}개) 이하입니다.")
        .defaultPriority("HIGH")
        .createdBy(1L)
        .build();
  }

  /** 커스텀 알림 템플릿 생성 */
  public static NotificationTemplate notificationTemplate(String type, String titleTemplate) {
    return NotificationTemplate.builder()
        .type(type)
        .titleTemplate(titleTemplate)
        .messageTemplate(type + " 메시지 템플릿")
        .defaultPriority("NORMAL")
        .createdBy(1L)
        .build();
  }

  /** 발주서 승인 대기 템플릿 */
  public static NotificationTemplate purchaseOrderPendingTemplate() {
    return NotificationTemplate.builder()
        .type("PURCHASE_ORDER_PENDING")
        .titleTemplate("발주서 승인 대기: ${orderNumber}")
        .messageTemplate("발주서 ${orderNumber}가 승인 대기 중입니다. 공급사: ${supplierName}")
        .defaultPriority("HIGH")
        .createdBy(1L)
        .build();
  }

  // ========== Command ==========

  /** 알림 템플릿 생성 커맨드 */
  public static CreateNotificationTemplateCommand createNotificationTemplateCommand() {
    return CreateNotificationTemplateCommand.builder()
        .type("LOW_STOCK")
        .titleTemplate("재고 부족 알림: ${productName}")
        .messageTemplate("${productName} 상품의 재고가 ${currentStock}개로 최소 수량(${minStock}개) 이하입니다.")
        .defaultPriority("HIGH")
        .build();
  }

  /** 커스텀 알림 템플릿 생성 커맨드 */
  public static CreateNotificationTemplateCommand createNotificationTemplateCommand(
      String type, String titleTemplate) {
    return CreateNotificationTemplateCommand.builder()
        .type(type)
        .titleTemplate(titleTemplate)
        .messageTemplate(type + " 메시지 템플릿")
        .defaultPriority("NORMAL")
        .build();
  }

  /** 알림 템플릿 수정 커맨드 */
  public static UpdateNotificationTemplateCommand updateNotificationTemplateCommand() {
    return UpdateNotificationTemplateCommand.builder()
        .titleTemplate("수정된 재고 부족 알림: ${productName}")
        .messageTemplate("수정된 메시지 - ${productName} 재고: ${currentStock}개")
        .defaultPriority("URGENT")
        .active(true)
        .build();
  }

  /** 커스텀 알림 템플릿 수정 커맨드 */
  public static UpdateNotificationTemplateCommand updateNotificationTemplateCommand(
      String titleTemplate, String messageTemplate, String defaultPriority, Boolean active) {
    return UpdateNotificationTemplateCommand.builder()
        .titleTemplate(titleTemplate)
        .messageTemplate(messageTemplate)
        .defaultPriority(defaultPriority)
        .active(active)
        .build();
  }
}
