package me.daejeong.andromeda.common.dto.notification;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 알림 템플릿 정보
 *
 * @param id 템플릿 ID
 * @param type 알림 유형 코드
 * @param titleTemplate 제목 템플릿
 * @param messageTemplate 내용 템플릿
 * @param defaultPriority 기본 우선순위
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record NotificationTemplateInfo(
    Long id,
    String type,
    String titleTemplate,
    String messageTemplate,
    String defaultPriority,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
