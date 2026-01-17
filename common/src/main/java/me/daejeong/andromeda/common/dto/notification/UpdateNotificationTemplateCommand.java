package me.daejeong.andromeda.common.dto.notification;

import lombok.Builder;

/**
 * 알림 템플릿 수정 커맨드
 *
 * @param titleTemplate 제목 템플릿
 * @param messageTemplate 내용 템플릿
 * @param defaultPriority 기본 우선순위
 * @param active 활성 여부
 */
@Builder
public record UpdateNotificationTemplateCommand(
    String titleTemplate, String messageTemplate, String defaultPriority, Boolean active) {}
