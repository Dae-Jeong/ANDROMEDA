package me.daejeong.andromeda.common.service.notification;

import java.util.List;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationTemplateCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationSettingsInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTemplateInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTypeInfo;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationSettingsCommand;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationTemplateCommand;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 알림 설정 서비스 */
public interface NotificationSettingsService {

  /** 알림 설정 조회 */
  NotificationSettingsInfo getNotificationSettings(ServiceContext context);

  /** 알림 설정 수정 */
  NotificationSettingsInfo updateNotificationSettings(
      UpdateNotificationSettingsCommand command, ServiceContext context);

  /** 알림 타입 목록 조회 */
  List<NotificationTypeInfo> getNotificationTypes(ServiceContext context);

  /** 알림 템플릿 목록 조회 */
  List<NotificationTemplateInfo> getNotificationTemplates(ServiceContext context);

  /** 알림 템플릿 상세 조회 */
  NotificationTemplateInfo getNotificationTemplate(Long templateId, ServiceContext context);

  /** 알림 템플릿 생성 */
  NotificationTemplateInfo createNotificationTemplate(
      CreateNotificationTemplateCommand command, ServiceContext context);

  /** 알림 템플릿 수정 */
  NotificationTemplateInfo updateNotificationTemplate(
      Long templateId, UpdateNotificationTemplateCommand command, ServiceContext context);

  /** 알림 템플릿 삭제 */
  void deleteNotificationTemplate(Long templateId, ServiceContext context);
}
