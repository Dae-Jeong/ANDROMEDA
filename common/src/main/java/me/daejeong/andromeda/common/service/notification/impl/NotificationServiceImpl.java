package me.daejeong.andromeda.common.service.notification.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.notification.Notification;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationCountInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.notification.NotificationRepository;
import me.daejeong.andromeda.common.service.notification.NotificationService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 알림 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService {

  private final NotificationRepository notificationRepository;

  @Override
  public List<NotificationInfo> getNotifications(
      NotificationSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public NotificationInfo getNotification(Long id, ServiceContext context) {
    var notification = findNotificationById(id);
    validateOwnership(notification, context);
    return toInfo(notification);
  }

  @Override
  public NotificationCountInfo getUnreadCount(ServiceContext context) {
    var unreadCount = notificationRepository.countByRecipientIdAndReadFalse(context.userId());
    return NotificationCountInfo.builder()
        .unreadCount(unreadCount)
        .highPriorityUnreadCount(0L) // TODO: 구현 필요
        .build();
  }

  @Override
  @Transactional
  public NotificationInfo markAsRead(Long id, ServiceContext context) {
    var notification = findNotificationById(id);
    validateOwnership(notification, context);
    notification.markAsRead();
    return toInfo(notification);
  }

  @Override
  @Transactional
  public void markAllAsRead(ServiceContext context) {
    notificationRepository.markAllAsReadByRecipientId(context.userId());
  }

  @Override
  @Transactional
  public void deleteNotification(Long id, ServiceContext context) {
    var notification = findNotificationById(id);
    validateOwnership(notification, context);
    notificationRepository.delete(notification);
  }

  @Override
  @Transactional
  public NotificationInfo createNotification(CreateNotificationCommand command) {
    var notification =
        Notification.builder()
            .recipientId(command.recipientId())
            .type(command.type())
            .title(command.title())
            .message(command.message())
            .priority(command.priority())
            .referenceType(command.referenceType())
            .referenceId(command.referenceId())
            .build();

    var saved = notificationRepository.save(notification);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public void sendLowStockNotification(Long productId, Long locationId, Long stockLevelId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void sendPurchaseOrderPendingNotification(Long purchaseOrderId) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  private Notification findNotificationById(Long id) {
    return notificationRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_001));
  }

  private void validateOwnership(Notification notification, ServiceContext context) {
    if (!notification.isOwnedBy(context.userId())) {
      throw new BusinessException(ErrorCode.NOTIFICATION_002);
    }
  }

  private NotificationInfo toInfo(Notification notification) {
    return NotificationInfo.builder()
        .id(notification.getId())
        .type(notification.getType())
        .title(notification.getTitle())
        .message(notification.getMessage())
        .priority(notification.getPriority())
        .referenceType(notification.getReferenceType())
        .referenceId(notification.getReferenceId())
        .referenceNumber(notification.getReferenceNumber())
        .read(notification.getRead())
        .readAt(notification.getReadAt())
        .createdAt(notification.getCreatedAt())
        .build();
  }
}
