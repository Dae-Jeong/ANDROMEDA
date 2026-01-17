package me.daejeong.andromeda.common.dto.notification;

import lombok.Builder;

/**
 * 알림 검색 조건
 *
 * @param type 알림 유형
 * @param read 읽음 여부 (true: 읽음만, false: 안읽음만, null: 전체)
 * @param priority 우선순위 (HIGH, MEDIUM, LOW)
 * @param referenceType 참조 타입
 */
@Builder
public record NotificationSearchCondition(
    String type, Boolean read, String priority, String referenceType) {}
