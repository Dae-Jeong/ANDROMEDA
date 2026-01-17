package me.daejeong.andromeda.api.service.notification;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationRequest;
import me.daejeong.andromeda.api.dto.response.notification.NotificationCountResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationResponse;
import me.daejeong.andromeda.api.dto.search.NotificationSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 알림 서비스 */
public interface NotificationService {

  /** 알림 목록 조회 */
  List<NotificationResponse> getNotifications(
      NotificationSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 알림 상세 조회 */
  NotificationResponse getNotification(Long id, RequestContext context);

  /** 읽지 않은 알림 개수 조회 */
  NotificationCountResponse getUnreadCount(RequestContext context);

  /** 알림 읽음 처리 */
  NotificationResponse markAsRead(Long id, RequestContext context);

  /** 전체 알림 읽음 처리 */
  void markAllAsRead(RequestContext context);

  /** 알림 삭제 */
  void deleteNotification(Long id, RequestContext context);

  // ==================== 내부 호출용 메서드 ====================

  /** 알림 생성 (내부 호출용 - 시스템 이벤트 발생 시) */
  NotificationResponse createNotification(CreateNotificationRequest request);

  /** 재고 부족 알림 발송 (배치/이벤트용) */
  void sendLowStockNotification(Long productId, Long locationId, Long stockLevelId);

  /** 발주서 승인 대기 알림 발송 (배치/이벤트용) */
  void sendPurchaseOrderPendingNotification(Long purchaseOrderId);
}
