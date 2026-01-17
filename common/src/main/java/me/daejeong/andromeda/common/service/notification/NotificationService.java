package me.daejeong.andromeda.common.service.notification;

import java.util.List;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationCountInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 알림 서비스 */
public interface NotificationService {

  /** 알림 목록 조회 */
  List<NotificationInfo> getNotifications(
      NotificationSearchCondition condition, PageRequest page, ServiceContext context);

  /** 알림 상세 조회 */
  NotificationInfo getNotification(Long id, ServiceContext context);

  /** 읽지 않은 알림 개수 조회 */
  NotificationCountInfo getUnreadCount(ServiceContext context);

  /** 알림 읽음 처리 */
  NotificationInfo markAsRead(Long id, ServiceContext context);

  /** 전체 알림 읽음 처리 */
  void markAllAsRead(ServiceContext context);

  /** 알림 삭제 */
  void deleteNotification(Long id, ServiceContext context);

  // ==================== 내부 호출용 메서드 ====================

  /** 알림 생성 (내부 호출용 - 시스템 이벤트 발생 시) */
  NotificationInfo createNotification(CreateNotificationCommand command);

  /** 재고 부족 알림 발송 (배치/이벤트용) */
  void sendLowStockNotification(Long productId, Long locationId, Long stockLevelId);

  /** 발주서 승인 대기 알림 발송 (배치/이벤트용) */
  void sendPurchaseOrderPendingNotification(Long purchaseOrderId);
}
