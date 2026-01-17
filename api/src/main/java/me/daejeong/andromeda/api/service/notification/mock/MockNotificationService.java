package me.daejeong.andromeda.api.service.notification.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationRequest;
import me.daejeong.andromeda.api.dto.response.notification.NotificationCountResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationResponse;
import me.daejeong.andromeda.api.dto.search.NotificationSearchCriteria;
import me.daejeong.andromeda.api.service.notification.NotificationService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockNotificationService implements NotificationService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, NotificationResponse> notifications = new ConcurrentHashMap<>();

  public MockNotificationService() {
    initMockData();
  }

  private void initMockData() {
    notifications.put(
        1L,
        NotificationResponse.builder()
            .id(1L)
            .type("LOW_STOCK")
            .title("재고 부족 경고")
            .message("키보드 E의 재고가 안전재고 수준 이하입니다")
            .priority("HIGH")
            .referenceType("INVENTORY")
            .referenceId(5L)
            .referenceNumber("PRD005")
            .read(false)
            .createdAt(LocalDateTime.now().minusHours(1))
            .build());
    notifications.put(
        2L,
        NotificationResponse.builder()
            .id(2L)
            .type("EXPIRING_LOT")
            .title("유통기한 임박")
            .message("LOT001의 유통기한이 30일 이내입니다")
            .priority("HIGH")
            .referenceType("LOT")
            .referenceId(10L)
            .referenceNumber("LOT001")
            .read(false)
            .createdAt(LocalDateTime.now().minusHours(2))
            .build());
    notifications.put(
        3L,
        NotificationResponse.builder()
            .id(3L)
            .type("PENDING_APPROVAL")
            .title("발주 승인 대기")
            .message("PO-2024-0005 발주가 승인 대기 중입니다")
            .priority("MEDIUM")
            .referenceType("PURCHASE_ORDER")
            .referenceId(5L)
            .referenceNumber("PO-2024-0005")
            .read(false)
            .createdAt(LocalDateTime.now().minusHours(3))
            .build());
    notifications.put(
        4L,
        NotificationResponse.builder()
            .id(4L)
            .type("ORDER_CONFIRMED")
            .title("주문 확정")
            .message("SO-2024-0010 주문이 확정되었습니다")
            .priority("LOW")
            .referenceType("SALES_ORDER")
            .referenceId(10L)
            .referenceNumber("SO-2024-0010")
            .read(true)
            .readAt(LocalDateTime.now().minusMinutes(30))
            .createdAt(LocalDateTime.now().minusHours(5))
            .build());
  }

  @Override
  public List<NotificationResponse> getNotifications(
      NotificationSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(notifications.values());
  }

  @Override
  public NotificationResponse getNotification(Long id, RequestContext context) {
    return notifications.get(id);
  }

  @Override
  public NotificationCountResponse getUnreadCount(RequestContext context) {
    long unreadCount =
        notifications.values().stream().filter(n -> !Boolean.TRUE.equals(n.read())).count();
    long highPriorityUnread =
        notifications.values().stream()
            .filter(n -> !Boolean.TRUE.equals(n.read()) && "HIGH".equals(n.priority()))
            .count();
    return NotificationCountResponse.builder()
        .unreadCount(unreadCount)
        .highPriorityUnreadCount(highPriorityUnread)
        .build();
  }

  @Override
  public NotificationResponse markAsRead(Long id, RequestContext context) {
    NotificationResponse existing = notifications.get(id);
    if (existing == null) return null;
    NotificationResponse updated =
        NotificationResponse.builder()
            .id(id)
            .type(existing.type())
            .title(existing.title())
            .message(existing.message())
            .priority(existing.priority())
            .referenceType(existing.referenceType())
            .referenceId(existing.referenceId())
            .referenceNumber(existing.referenceNumber())
            .read(true)
            .readAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .build();
    notifications.put(id, updated);
    return updated;
  }

  @Override
  public void markAllAsRead(RequestContext context) {
    notifications.forEach(
        (id, notification) -> {
          if (!Boolean.TRUE.equals(notification.read())) {
            NotificationResponse updated =
                NotificationResponse.builder()
                    .id(id)
                    .type(notification.type())
                    .title(notification.title())
                    .message(notification.message())
                    .priority(notification.priority())
                    .referenceType(notification.referenceType())
                    .referenceId(notification.referenceId())
                    .referenceNumber(notification.referenceNumber())
                    .read(true)
                    .readAt(LocalDateTime.now())
                    .createdAt(notification.createdAt())
                    .build();
            notifications.put(id, updated);
          }
        });
  }

  @Override
  public void deleteNotification(Long id, RequestContext context) {
    notifications.remove(id);
  }

  // ==================== 내부 호출용 메서드 ====================

  @Override
  public NotificationResponse createNotification(CreateNotificationRequest request) {
    Long id = idGenerator.incrementAndGet();
    NotificationResponse notification =
        NotificationResponse.builder()
            .id(id)
            .type(request.type())
            .title(request.title())
            .message(request.message())
            .priority(request.priority() != null ? request.priority() : "NORMAL")
            .referenceType(request.referenceType())
            .referenceId(request.referenceId())
            .read(false)
            .createdAt(LocalDateTime.now())
            .build();
    notifications.put(id, notification);
    return notification;
  }

  @Override
  public void sendLowStockNotification(Long productId, Long locationId, Long stockLevelId) {
    // Mock: 재고 부족 알림 생성
    Long id = idGenerator.incrementAndGet();
    notifications.put(
        id,
        NotificationResponse.builder()
            .id(id)
            .type("LOW_STOCK")
            .title("재고 부족 경고")
            .message("상품 ID " + productId + "의 재고가 안전재고 수준 이하입니다")
            .priority("HIGH")
            .referenceType("STOCK_LEVEL")
            .referenceId(stockLevelId)
            .read(false)
            .createdAt(LocalDateTime.now())
            .build());
  }

  @Override
  public void sendPurchaseOrderPendingNotification(Long purchaseOrderId) {
    // Mock: 발주 승인 대기 알림 생성
    Long id = idGenerator.incrementAndGet();
    notifications.put(
        id,
        NotificationResponse.builder()
            .id(id)
            .type("PENDING_APPROVAL")
            .title("발주 승인 대기")
            .message("발주 ID " + purchaseOrderId + "가 승인 대기 중입니다")
            .priority("MEDIUM")
            .referenceType("PURCHASE_ORDER")
            .referenceId(purchaseOrderId)
            .read(false)
            .createdAt(LocalDateTime.now())
            .build());
  }
}
