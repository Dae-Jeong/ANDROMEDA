package me.daejeong.andromeda.common.service.notification.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationCountInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationSearchCondition;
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

  @Override
  public List<NotificationInfo> getNotifications(
      NotificationSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public NotificationInfo getNotification(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public NotificationCountInfo getUnreadCount(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public NotificationInfo markAsRead(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void markAllAsRead(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteNotification(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public NotificationInfo createNotification(CreateNotificationCommand command) {
    throw new UnsupportedOperationException("Not implemented yet");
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
}
