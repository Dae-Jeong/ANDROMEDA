package me.daejeong.andromeda.common.service.notification.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationTemplateCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationSettingsInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTemplateInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTypeInfo;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationSettingsCommand;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationTemplateCommand;
import me.daejeong.andromeda.common.service.notification.NotificationSettingsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 알림 설정 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationSettingsServiceImpl implements NotificationSettingsService {

  @Override
  public NotificationSettingsInfo getNotificationSettings(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public NotificationSettingsInfo updateNotificationSettings(
      UpdateNotificationSettingsCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<NotificationTypeInfo> getNotificationTypes(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<NotificationTemplateInfo> getNotificationTemplates(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public NotificationTemplateInfo getNotificationTemplate(Long templateId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public NotificationTemplateInfo createNotificationTemplate(
      CreateNotificationTemplateCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public NotificationTemplateInfo updateNotificationTemplate(
      Long templateId, UpdateNotificationTemplateCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteNotificationTemplate(Long templateId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
