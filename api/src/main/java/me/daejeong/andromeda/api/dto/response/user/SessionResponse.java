package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import lombok.Builder;

/* 세션 응답 DTO */
@Builder
public record SessionResponse(
    /* 세션 ID */
    String sessionId,

    /* 사용자 ID */
    Long userId,

    /* IP 주소 */
    String ipAddress,

    /* User Agent */
    String userAgent,

    /* 로그인 시간 */
    LocalDateTime loginAt,

    /* 마지막 활동 시간 */
    LocalDateTime lastActivityAt,

    /* 만료 시간 */
    LocalDateTime expiresAt,

    /* 활성 여부 */
    Boolean active) {}
