package me.daejeong.andromeda.common.dto.notification;

import lombok.Builder;

/**
 * 읽지 않은 알림 개수 정보
 *
 * @param unreadCount 읽지 않은 알림 총 개수
 * @param highPriorityUnreadCount 높은 우선순위 미읽음 개수
 */
@Builder
public record NotificationCountInfo(Long unreadCount, Long highPriorityUnreadCount) {}
