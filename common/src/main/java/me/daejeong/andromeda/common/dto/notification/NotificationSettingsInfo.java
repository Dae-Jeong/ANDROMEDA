package me.daejeong.andromeda.common.dto.notification;

import java.util.Map;
import java.util.Set;
import lombok.Builder;

/**
 * 알림 설정 정보
 *
 * @param userId 사용자 ID
 * @param channelSettings 채널별 활성화 설정
 * @param typeSettings 알림 유형별 활성화 설정
 * @param receivePriorities 수신할 알림 우선순위
 */
@Builder
public record NotificationSettingsInfo(
    Long userId,
    Map<String, Boolean> channelSettings,
    Map<String, Boolean> typeSettings,
    Set<String> receivePriorities) {}
