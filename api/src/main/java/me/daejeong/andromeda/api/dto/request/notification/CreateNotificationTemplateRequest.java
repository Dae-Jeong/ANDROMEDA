package me.daejeong.andromeda.api.dto.request.notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 알림 템플릿 생성 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>알림 유형별로 제목/내용 템플릿 정의
 *   <li>템플릿 변수 지원 (예: {productName}, {quantity})
 *   <li>관리자만 생성/수정 가능
 * </ul>
 */
@Builder
public record CreateNotificationTemplateRequest(
    /* 알림 유형 코드 */
    @NotBlank(message = "알림 유형은 필수입니다") @Size(max = 50, message = "알림 유형은 50자를 초과할 수 없습니다")
        String type,

    /* 제목 템플릿 */
    @NotBlank(message = "제목 템플릿은 필수입니다") @Size(max = 200, message = "제목 템플릿은 200자를 초과할 수 없습니다")
        String titleTemplate,

    /* 내용 템플릿 */
    @NotBlank(message = "내용 템플릿은 필수입니다") @Size(max = 2000, message = "내용 템플릿은 2000자를 초과할 수 없습니다")
        String messageTemplate,

    /* 기본 우선순위 */
    @Size(max = 20, message = "우선순위는 20자를 초과할 수 없습니다") String defaultPriority) {}
