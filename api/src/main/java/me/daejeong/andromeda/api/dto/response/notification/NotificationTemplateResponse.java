package me.daejeong.andromeda.api.dto.response.notification;

import java.time.LocalDateTime;
import lombok.Builder;

/** 알림 템플릿 응답 DTO */
@Builder
public record NotificationTemplateResponse(
    /* 템플릿 ID */
    Long id,

    /* 알림 유형 코드 */
    String type,

    /* 제목 템플릿 */
    String titleTemplate,

    /* 내용 템플릿 */
    String messageTemplate,

    /* 기본 우선순위 */
    String defaultPriority,

    /* 활성 여부 */
    Boolean active,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
