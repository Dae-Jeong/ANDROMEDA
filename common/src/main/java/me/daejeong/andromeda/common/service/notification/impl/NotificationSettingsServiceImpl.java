package me.daejeong.andromeda.common.service.notification.impl;

import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.notification.NotificationSettings;
import me.daejeong.andromeda.common.domain.notification.NotificationTemplate;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationTemplateCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationSettingsInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTemplateInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTypeInfo;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationSettingsCommand;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationTemplateCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.notification.NotificationSettingsRepository;
import me.daejeong.andromeda.common.repository.notification.NotificationTemplateRepository;
import me.daejeong.andromeda.common.service.notification.NotificationSettingsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 알림 설정 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationSettingsServiceImpl implements NotificationSettingsService {

  private final NotificationSettingsRepository notificationSettingsRepository;
  private final NotificationTemplateRepository notificationTemplateRepository;

  @Override
  @Transactional
  public NotificationSettingsInfo getNotificationSettings(ServiceContext context) {
    var settings =
        notificationSettingsRepository
            .findByUserId(context.userId())
            .orElseGet(() -> createDefaultSettings(context.userId()));

    return toSettingsInfo(settings);
  }

  @Override
  @Transactional
  public NotificationSettingsInfo updateNotificationSettings(
      UpdateNotificationSettingsCommand command, ServiceContext context) {
    var settings =
        notificationSettingsRepository
            .findByUserId(context.userId())
            .orElseGet(() -> createDefaultSettings(context.userId()));

    settings.update(
        command.channelSettings(),
        command.typeSettings(),
        command.receivePriorities(),
        context.userId());

    return toSettingsInfo(settings);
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
    var template = findTemplateById(templateId);
    return toTemplateInfo(template);
  }

  @Override
  @Transactional
  public NotificationTemplateInfo createNotificationTemplate(
      CreateNotificationTemplateCommand command, ServiceContext context) {
    // 타입 중복 검증
    if (notificationTemplateRepository.existsByType(command.type())) {
      throw new BusinessException(ErrorCode.NOTIFICATION_005);
    }

    var template =
        NotificationTemplate.builder()
            .type(command.type())
            .titleTemplate(command.titleTemplate())
            .messageTemplate(command.messageTemplate())
            .defaultPriority(command.defaultPriority())
            .createdBy(context.userId())
            .build();

    var saved = notificationTemplateRepository.save(template);
    return toTemplateInfo(saved);
  }

  @Override
  @Transactional
  public NotificationTemplateInfo updateNotificationTemplate(
      Long templateId, UpdateNotificationTemplateCommand command, ServiceContext context) {
    var template = findTemplateById(templateId);

    template.update(
        command.titleTemplate(),
        command.messageTemplate(),
        command.defaultPriority(),
        command.active(),
        context.userId());

    return toTemplateInfo(template);
  }

  @Override
  @Transactional
  public void deleteNotificationTemplate(Long templateId, ServiceContext context) {
    var template = findTemplateById(templateId);
    template.deactivate(context.userId());
  }

  private NotificationSettings createDefaultSettings(Long userId) {
    var settings = NotificationSettings.builder().userId(userId).build();
    return notificationSettingsRepository.save(settings);
  }

  private NotificationTemplate findTemplateById(Long id) {
    return notificationTemplateRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOTIFICATION_004));
  }

  private NotificationSettingsInfo toSettingsInfo(NotificationSettings settings) {
    return NotificationSettingsInfo.builder()
        .userId(settings.getUserId())
        .channelSettings(Map.of()) // TODO: JSON 파싱 구현
        .typeSettings(Map.of()) // TODO: JSON 파싱 구현
        .receivePriorities(Set.of()) // TODO: JSON 파싱 구현
        .build();
  }

  private NotificationTemplateInfo toTemplateInfo(NotificationTemplate template) {
    return NotificationTemplateInfo.builder()
        .id(template.getId())
        .type(template.getType())
        .titleTemplate(template.getTitleTemplate())
        .messageTemplate(template.getMessageTemplate())
        .defaultPriority(template.getDefaultPriority())
        .active(template.getActive())
        .createdAt(template.getCreatedAt())
        .createdBy(template.getCreatedBy())
        .updatedAt(template.getUpdatedAt())
        .updatedBy(template.getUpdatedBy())
        .build();
  }
}
