package me.daejeong.andromeda.api.service.notification;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationSettingsRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.response.notification.NotificationSettingsResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTemplateResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTypeResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 알림 설정 서비스 */
public interface NotificationSettingsService {

  /** 알림 설정 조회 */
  NotificationSettingsResponse getNotificationSettings(RequestContext context);

  /** 알림 설정 수정 */
  NotificationSettingsResponse updateNotificationSettings(
      UpdateNotificationSettingsRequest request, RequestContext context);

  /** 알림 타입 목록 조회 */
  List<NotificationTypeResponse> getNotificationTypes(RequestContext context);

  /** 알림 템플릿 목록 조회 */
  List<NotificationTemplateResponse> getNotificationTemplates(RequestContext context);

  /** 알림 템플릿 상세 조회 */
  NotificationTemplateResponse getNotificationTemplate(Long templateId, RequestContext context);

  /** 알림 템플릿 생성 */
  NotificationTemplateResponse createNotificationTemplate(
      CreateNotificationTemplateRequest request, RequestContext context);

  /** 알림 템플릿 수정 */
  NotificationTemplateResponse updateNotificationTemplate(
      Long templateId, UpdateNotificationTemplateRequest request, RequestContext context);

  /** 알림 템플릿 삭제 */
  void deleteNotificationTemplate(Long templateId, RequestContext context);
}
