package me.daejeong.andromeda.api.dto.request.notification;

import jakarta.validation.constraints.NotNull;
import java.util.Map;
import java.util.Set;
import lombok.Builder;

/**
 * 알림 설정 전체 교체 요청 DTO (PUT)
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>채널별 활성화 여부: 웹, 이메일, SMS 등
 *   <li>알림 유형별 활성화 여부: LOW_STOCK, PENDING_APPROVAL 등
 *   <li>전체 교체 (PUT) 방식으로 기존 설정 덮어쓰기
 * </ul>
 */
@Builder
public record UpdateNotificationSettingsRequest(
    /* 채널별 활성화 설정 (WEB, EMAIL, SMS) */
    @NotNull(message = "채널 설정은 필수입니다") Map<String, Boolean> channelSettings,

    /* 알림 유형별 활성화 설정 */
    @NotNull(message = "알림 유형 설정은 필수입니다") Map<String, Boolean> typeSettings,

    /* 수신할 알림 우선순위 (HIGH, MEDIUM, LOW) */
    Set<String> receivePriorities) {}
