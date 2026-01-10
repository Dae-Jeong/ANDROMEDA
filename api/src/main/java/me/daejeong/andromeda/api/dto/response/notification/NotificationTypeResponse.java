package me.daejeong.andromeda.api.dto.response.notification;

import lombok.Builder;

/**
 * 알림 유형 응답 DTO
 *
 * <p>알림 설정 화면에서 사용 가능한 알림 유형 목록 조회용
 */
@Builder
public record NotificationTypeResponse(
    /* 알림 유형 코드 */
    String code,

    /* 알림 유형 이름 */
    String name,

    /* 설명 */
    String description,

    /* 카테고리 (INVENTORY, ORDER, PURCHASE, SYSTEM) */
    String category,

    /* 기본 활성화 여부 */
    Boolean defaultEnabled) {}
