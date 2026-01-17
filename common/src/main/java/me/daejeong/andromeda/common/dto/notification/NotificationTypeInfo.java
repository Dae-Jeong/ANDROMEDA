package me.daejeong.andromeda.common.dto.notification;

import lombok.Builder;

/**
 * 알림 유형 정보
 *
 * @param code 알림 유형 코드
 * @param name 알림 유형 이름
 * @param description 설명
 * @param category 카테고리 (INVENTORY, ORDER, PURCHASE, SYSTEM)
 * @param defaultEnabled 기본 활성화 여부
 */
@Builder
public record NotificationTypeInfo(
    String code, String name, String description, String category, Boolean defaultEnabled) {}
