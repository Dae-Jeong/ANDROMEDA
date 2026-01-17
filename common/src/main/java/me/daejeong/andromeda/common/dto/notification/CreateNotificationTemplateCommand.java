package me.daejeong.andromeda.common.dto.notification;

import lombok.Builder;

/**
 * 알림 템플릿 생성 커맨드
 *
 * @param type 알림 유형 코드
 * @param titleTemplate 제목 템플릿
 * @param messageTemplate 내용 템플릿
 * @param defaultPriority 기본 우선순위
 */
@Builder
public record CreateNotificationTemplateCommand(
    String type, String titleTemplate, String messageTemplate, String defaultPriority) {}
