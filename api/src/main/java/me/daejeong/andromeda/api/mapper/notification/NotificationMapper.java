package me.daejeong.andromeda.api.mapper.notification;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationRequest;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationSettingsRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.response.notification.NotificationCountResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationSettingsResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTemplateResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTypeResponse;
import me.daejeong.andromeda.api.dto.search.NotificationSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationCommand;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationTemplateCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationCountInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationSearchCondition;
import me.daejeong.andromeda.common.dto.notification.NotificationSettingsInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTemplateInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTypeInfo;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationSettingsCommand;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationTemplateCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** Notification API DTO ↔ Service DTO 변환 매퍼 */
@Component
public class NotificationMapper {

  // ===== Request → Command =====

  public CreateNotificationCommand toCommand(CreateNotificationRequest request) {
    return CreateNotificationCommand.builder()
        .type(request.type())
        .recipientId(request.recipientId())
        .title(request.title())
        .message(request.message())
        .priority(request.priority())
        .referenceType(request.referenceType())
        .referenceId(request.referenceId())
        .templateVariables(request.templateVariables())
        .build();
  }

  public NotificationSearchCondition toCondition(NotificationSearchCriteria criteria) {
    return NotificationSearchCondition.builder()
        .type(criteria.type())
        .read(criteria.read())
        .priority(criteria.priority())
        .referenceType(criteria.referenceType())
        .build();
  }

  public UpdateNotificationSettingsCommand toCommand(UpdateNotificationSettingsRequest request) {
    return UpdateNotificationSettingsCommand.builder()
        .channelSettings(request.channelSettings())
        .typeSettings(request.typeSettings())
        .receivePriorities(request.receivePriorities())
        .build();
  }

  public CreateNotificationTemplateCommand toCommand(CreateNotificationTemplateRequest request) {
    return CreateNotificationTemplateCommand.builder()
        .type(request.type())
        .titleTemplate(request.titleTemplate())
        .messageTemplate(request.messageTemplate())
        .defaultPriority(request.defaultPriority())
        .build();
  }

  public UpdateNotificationTemplateCommand toCommand(UpdateNotificationTemplateRequest request) {
    return UpdateNotificationTemplateCommand.builder()
        .titleTemplate(request.titleTemplate())
        .messageTemplate(request.messageTemplate())
        .defaultPriority(request.defaultPriority())
        .active(request.active())
        .build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info → Response =====

  public NotificationResponse toResponse(NotificationInfo info) {
    return NotificationResponse.builder()
        .id(info.id())
        .type(info.type())
        .title(info.title())
        .message(info.message())
        .priority(info.priority())
        .referenceType(info.referenceType())
        .referenceId(info.referenceId())
        .referenceNumber(info.referenceNumber())
        .read(info.read())
        .readAt(info.readAt())
        .createdAt(info.createdAt())
        .build();
  }

  public List<NotificationResponse> toNotificationResponseList(List<NotificationInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public NotificationCountResponse toResponse(NotificationCountInfo info) {
    return NotificationCountResponse.builder()
        .unreadCount(info.unreadCount())
        .highPriorityUnreadCount(info.highPriorityUnreadCount())
        .build();
  }

  public NotificationSettingsResponse toResponse(NotificationSettingsInfo info) {
    return NotificationSettingsResponse.builder()
        .userId(info.userId())
        .channelSettings(info.channelSettings())
        .typeSettings(info.typeSettings())
        .receivePriorities(info.receivePriorities())
        .build();
  }

  public NotificationTypeResponse toResponse(NotificationTypeInfo info) {
    return NotificationTypeResponse.builder()
        .code(info.code())
        .name(info.name())
        .description(info.description())
        .category(info.category())
        .defaultEnabled(info.defaultEnabled())
        .build();
  }

  public List<NotificationTypeResponse> toNotificationTypeResponseList(
      List<NotificationTypeInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }

  public NotificationTemplateResponse toResponse(NotificationTemplateInfo info) {
    return NotificationTemplateResponse.builder()
        .id(info.id())
        .type(info.type())
        .titleTemplate(info.titleTemplate())
        .messageTemplate(info.messageTemplate())
        .defaultPriority(info.defaultPriority())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<NotificationTemplateResponse> toNotificationTemplateResponseList(
      List<NotificationTemplateInfo> infoList) {
    return infoList.stream().map(this::toResponse).toList();
  }
}
