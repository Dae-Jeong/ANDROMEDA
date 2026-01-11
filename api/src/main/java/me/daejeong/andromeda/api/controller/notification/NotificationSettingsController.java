package me.daejeong.andromeda.api.controller.notification;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.notification.NotificationSettingsDocs;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationSettingsRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.response.notification.NotificationSettingsResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTemplateResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTypeResponse;
import me.daejeong.andromeda.api.service.notification.NotificationSettingsService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 알림 설정 관리 API
 *
 * <p>알림 설정, 알림 타입, 알림 템플릿 관리 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/notification-settings")
@RequiredArgsConstructor
public class NotificationSettingsController {

  private final NotificationSettingsService notificationSettingsService;

  /** 알림 설정 조회 */
  @ApiDocs(NotificationSettingsDocs.GetNotificationSettings.class)
  @GetMapping
  public ResponseEntity<ApiBody<NotificationSettingsResponse>> getNotificationSettings(
      @Context RequestContext context) {
    return ApiResponse.ok(notificationSettingsService.getNotificationSettings(context));
  }

  /** 알림 설정 전체 교체 */
  @ApiDocs(NotificationSettingsDocs.UpdateNotificationSettings.class)
  @PutMapping
  public ResponseEntity<ApiBody<NotificationSettingsResponse>> updateNotificationSettings(
      @RequestBody @Valid UpdateNotificationSettingsRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(notificationSettingsService.updateNotificationSettings(request, context));
  }

  /** 알림 타입 목록 조회 */
  @ApiDocs(NotificationSettingsDocs.GetNotificationTypes.class)
  @GetMapping("/types")
  public ResponseEntity<ApiBody<List<NotificationTypeResponse>>> getNotificationTypes(
      @Context RequestContext context) {
    return ApiResponse.ok(notificationSettingsService.getNotificationTypes(context));
  }

  /** 알림 템플릿 목록 조회 */
  @ApiDocs(NotificationSettingsDocs.GetNotificationTemplates.class)
  @GetMapping("/templates")
  public ResponseEntity<ApiBody<List<NotificationTemplateResponse>>> getNotificationTemplates(
      @Context RequestContext context) {
    return ApiResponse.ok(notificationSettingsService.getNotificationTemplates(context));
  }

  /** 알림 템플릿 생성 */
  @ApiDocs(NotificationSettingsDocs.CreateNotificationTemplate.class)
  @PostMapping("/templates")
  public ResponseEntity<ApiBody<NotificationTemplateResponse>> createNotificationTemplate(
      @RequestBody @Valid CreateNotificationTemplateRequest request,
      @Context RequestContext context) {
    return ApiResponse.created(
        notificationSettingsService.createNotificationTemplate(request, context));
  }

  /** 알림 템플릿 수정 */
  @ApiDocs(NotificationSettingsDocs.UpdateNotificationTemplate.class)
  @PatchMapping("/templates/{templateId}")
  public ResponseEntity<ApiBody<NotificationTemplateResponse>> updateNotificationTemplate(
      @PathVariable Long templateId,
      @RequestBody @Valid UpdateNotificationTemplateRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(
        notificationSettingsService.updateNotificationTemplate(templateId, request, context));
  }

  /** 알림 템플릿 삭제 */
  @ApiDocs(NotificationSettingsDocs.DeleteNotificationTemplate.class)
  @DeleteMapping("/templates/{templateId}")
  public ResponseEntity<Void> deleteNotificationTemplate(
      @PathVariable Long templateId, @Context RequestContext context) {
    notificationSettingsService.deleteNotificationTemplate(templateId, context);
    return ApiResponse.noContent();
  }
}
