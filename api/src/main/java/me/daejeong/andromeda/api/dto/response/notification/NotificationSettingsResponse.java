package me.daejeong.andromeda.api.dto.response.notification;

import java.util.Map;
import java.util.Set;
import lombok.Builder;

/** 알림 설정 응답 DTO */
@Builder
public record NotificationSettingsResponse(
    /* 사용자 ID */
    Long userId,

    /* 채널별 활성화 설정 */
    Map<String, Boolean> channelSettings,

    /* 알림 유형별 활성화 설정 */
    Map<String, Boolean> typeSettings,

    /* 수신할 알림 우선순위 */
    Set<String> receivePriorities) {}
