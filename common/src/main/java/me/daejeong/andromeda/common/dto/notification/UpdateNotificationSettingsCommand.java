package me.daejeong.andromeda.common.dto.notification;

import java.util.Map;
import java.util.Set;
import lombok.Builder;

/**
 * 알림 설정 수정 커맨드
 *
 * @param channelSettings 채널별 활성화 설정 (WEB, EMAIL, SMS)
 * @param typeSettings 알림 유형별 활성화 설정
 * @param receivePriorities 수신할 알림 우선순위 (HIGH, MEDIUM, LOW)
 */
@Builder
public record UpdateNotificationSettingsCommand(
    Map<String, Boolean> channelSettings,
    Map<String, Boolean> typeSettings,
    Set<String> receivePriorities) {}
