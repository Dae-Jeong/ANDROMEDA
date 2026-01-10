package me.daejeong.andromeda.api.dto.response.notification;

import lombok.Builder;

/** 읽지 않은 알림 개수 응답 DTO */
@Builder
public record NotificationCountResponse(
    /* 읽지 않은 알림 총 개수 */
    Long unreadCount,

    /* 높은 우선순위 미읽음 개수 */
    Long highPriorityUnreadCount) {}
