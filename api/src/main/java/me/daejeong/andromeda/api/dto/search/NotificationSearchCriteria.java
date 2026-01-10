package me.daejeong.andromeda.api.dto.search;

import lombok.Builder;

/** 알림 검색 조건 DTO */
@Builder
public record NotificationSearchCriteria(
    /* 알림 유형 */
    String type,

    /* 읽음 여부 (true: 읽음만, false: 안읽음만, null: 전체) */
    Boolean read,

    /* 우선순위 (HIGH, MEDIUM, LOW) */
    String priority,

    /* 참조 타입 */
    String referenceType) {}
