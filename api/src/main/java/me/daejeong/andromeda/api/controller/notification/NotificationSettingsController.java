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
import me.daejeong.andromeda.api.mapper.notification.NotificationMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.notification.NotificationSettingsService;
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
  private final NotificationMapper notificationMapper;

  /** 알림 설정 조회 */
  @ApiDocs(NotificationSettingsDocs.GetNotificationSettings.class)
  @GetMapping
  public ResponseEntity<ApiBody<NotificationSettingsResponse>> getNotificationSettings(
      @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationSettingsService.getNotificationSettings(serviceContext);
    return ApiResponse.ok(notificationMapper.toResponse(result));
  }

  /** 알림 설정 전체 교체 */
  @ApiDocs(NotificationSettingsDocs.UpdateNotificationSettings.class)
  @PutMapping
  public ResponseEntity<ApiBody<NotificationSettingsResponse>> updateNotificationSettings(
      @RequestBody @Valid UpdateNotificationSettingsRequest request,
      @Context RequestContext context) {
    var command = notificationMapper.toCommand(request);
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationSettingsService.updateNotificationSettings(command, serviceContext);
    return ApiResponse.ok(notificationMapper.toResponse(result));
  }

  /** 알림 타입 목록 조회 */
  @ApiDocs(NotificationSettingsDocs.GetNotificationTypes.class)
  @GetMapping("/types")
  public ResponseEntity<ApiBody<List<NotificationTypeResponse>>> getNotificationTypes(
      @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationSettingsService.getNotificationTypes(serviceContext);
    return ApiResponse.ok(notificationMapper.toNotificationTypeResponseList(result));
  }

  /** 알림 템플릿 목록 조회 */
  @ApiDocs(NotificationSettingsDocs.GetNotificationTemplates.class)
  @GetMapping("/templates")
  public ResponseEntity<ApiBody<List<NotificationTemplateResponse>>> getNotificationTemplates(
      @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationSettingsService.getNotificationTemplates(serviceContext);
    return ApiResponse.ok(notificationMapper.toNotificationTemplateResponseList(result));
  }

  /** 알림 템플릿 생성 */
  @ApiDocs(NotificationSettingsDocs.CreateNotificationTemplate.class)
  @PostMapping("/templates")
  public ResponseEntity<ApiBody<NotificationTemplateResponse>> createNotificationTemplate(
      @RequestBody @Valid CreateNotificationTemplateRequest request,
      @Context RequestContext context) {
    var command = notificationMapper.toCommand(request);
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationSettingsService.createNotificationTemplate(command, serviceContext);
    return ApiResponse.created(notificationMapper.toResponse(result));
  }

  /** 알림 템플릿 수정 */
  @ApiDocs(NotificationSettingsDocs.UpdateNotificationTemplate.class)
  @PatchMapping("/templates/{templateId}")
  public ResponseEntity<ApiBody<NotificationTemplateResponse>> updateNotificationTemplate(
      @PathVariable Long templateId,
      @RequestBody @Valid UpdateNotificationTemplateRequest request,
      @Context RequestContext context) {
    var command = notificationMapper.toCommand(request);
    var serviceContext = notificationMapper.toServiceContext(context);
    var result =
        notificationSettingsService.updateNotificationTemplate(templateId, command, serviceContext);
    return ApiResponse.ok(notificationMapper.toResponse(result));
  }

  /** 알림 템플릿 삭제 */
  @ApiDocs(NotificationSettingsDocs.DeleteNotificationTemplate.class)
  @DeleteMapping("/templates/{templateId}")
  public ResponseEntity<Void> deleteNotificationTemplate(
      @PathVariable Long templateId, @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    notificationSettingsService.deleteNotificationTemplate(templateId, serviceContext);
    return ApiResponse.noContent();
  }
}
