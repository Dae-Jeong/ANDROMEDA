package me.daejeong.andromeda.api.dto.request.notification;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/** 알림 템플릿 수정 요청 DTO (부분 수정) */
@Builder
public record UpdateNotificationTemplateRequest(
    /* 제목 템플릿 */
    @Size(max = 200, message = "제목 템플릿은 200자를 초과할 수 없습니다") String titleTemplate,

    /* 내용 템플릿 */
    @Size(max = 2000, message = "내용 템플릿은 2000자를 초과할 수 없습니다") String messageTemplate,

    /* 기본 우선순위 */
    @Size(max = 20, message = "우선순위는 20자를 초과할 수 없습니다") String defaultPriority,

    /* 활성 여부 */
    Boolean active) {}
