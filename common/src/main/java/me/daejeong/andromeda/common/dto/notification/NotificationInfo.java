package me.daejeong.andromeda.common.dto.notification;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 알림 정보
 *
 * @param id 알림 ID
 * @param type 알림 유형
 * @param title 알림 제목
 * @param message 알림 내용
 * @param priority 우선순위 (HIGH, MEDIUM, LOW)
 * @param referenceType 참조 타입 (PURCHASE_ORDER, INBOUND_RECEIPT, SALES_ORDER 등)
 * @param referenceId 참조 ID
 * @param referenceNumber 참조 번호
 * @param read 읽음 여부
 * @param readAt 읽은 시각
 * @param createdAt 생성일시
 */
@Builder
public record NotificationInfo(
    Long id,
    String type,
    String title,
    String message,
    String priority,
    String referenceType,
    Long referenceId,
    String referenceNumber,
    Boolean read,
    LocalDateTime readAt,
    LocalDateTime createdAt) {}
