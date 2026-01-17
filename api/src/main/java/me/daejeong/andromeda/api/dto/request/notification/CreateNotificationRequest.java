package me.daejeong.andromeda.api.dto.request.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import lombok.Builder;

/**
 * 알림 생성 요청 DTO (내부 호출용)
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>시스템 이벤트 발생 시 알림 생성에 사용
 *   <li>템플릿 기반 메시지 생성 지원
 *   <li>수신자 및 우선순위 지정 가능
 * </ul>
 */
@Builder
public record CreateNotificationRequest(
    /* 알림 유형 */
    @NotBlank(message = "알림 유형은 필수입니다") String type,

    /* 수신자 사용자 ID */
    @NotNull(message = "수신자 ID는 필수입니다") Long recipientId,

    /* 알림 제목 */
    @NotBlank(message = "알림 제목은 필수입니다") @Size(max = 200, message = "제목은 200자를 초과할 수 없습니다")
        String title,

    /* 알림 내용 */
    @NotBlank(message = "알림 내용은 필수입니다") @Size(max = 2000, message = "내용은 2000자를 초과할 수 없습니다")
        String message,

    /* 우선순위 (LOW, NORMAL, HIGH, URGENT) */
    String priority,

    /* 참조 엔티티 유형 (예: PURCHASE_ORDER, STOCK_LEVEL) */
    String referenceType,

    /* 참조 엔티티 ID */
    Long referenceId,

    /* 템플릿 변수 (템플릿 기반 생성 시 사용) */
    Map<String, Object> templateVariables) {}
