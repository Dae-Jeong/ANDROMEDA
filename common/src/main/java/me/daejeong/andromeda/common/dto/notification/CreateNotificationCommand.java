package me.daejeong.andromeda.common.dto.notification;

import java.util.Map;
import lombok.Builder;

/**
 * 알림 생성 커맨드 (내부 호출용)
 *
 * @param type 알림 유형
 * @param recipientId 수신자 사용자 ID
 * @param title 알림 제목
 * @param message 알림 내용
 * @param priority 우선순위 (LOW, NORMAL, HIGH, URGENT)
 * @param referenceType 참조 엔티티 유형 (예: PURCHASE_ORDER, STOCK_LEVEL)
 * @param referenceId 참조 엔티티 ID
 * @param templateVariables 템플릿 변수 (템플릿 기반 생성 시 사용)
 */
@Builder
public record CreateNotificationCommand(
    String type,
    Long recipientId,
    String title,
    String message,
    String priority,
    String referenceType,
    Long referenceId,
    Map<String, Object> templateVariables) {}
