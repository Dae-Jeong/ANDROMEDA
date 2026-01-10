package me.daejeong.andromeda.api.dto.response.analytics;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 최근 활동 응답 DTO
 *
 * <p>대시보드의 최근 활동 타임라인용
 */
@Builder
public record RecentActivityResponse(
    /* 활동 ID */
    Long id,

    /* 활동 유형 (ORDER, INBOUND, OUTBOUND, PURCHASE, INVENTORY_ADJUST) */
    String activityType,

    /* 참조 ID (주문ID, 입고ID 등) */
    Long referenceId,

    /* 참조 번호 (SO-2024-00001, IR-2024-00001 등) */
    String referenceNumber,

    /* 활동 설명 */
    String description,

    /* 관련 금액 (있는 경우) */
    BigDecimal amount,

    /* 활동자 ID */
    Long actorId,

    /* 활동자 이름 */
    String actorName,

    /* 활동 일시 */
    LocalDateTime activityAt) {}
