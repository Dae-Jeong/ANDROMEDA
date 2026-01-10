package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 사용자 활동 이력 응답 DTO
 *
 * <p>사용: GET /users/{userId}/audit-logs
 *
 * <p>기록 대상 액션:
 *
 * <ul>
 *   <li>LOGIN: 로그인
 *   <li>LOGOUT: 로그아웃
 *   <li>PASSWORD_CHANGE: 비밀번호 변경
 *   <li>ROLE_CHANGE: 역할 변경
 *   <li>CREATE: 생성 작업
 *   <li>UPDATE: 수정 작업
 *   <li>DELETE: 삭제 작업
 *   <li>APPROVE: 승인 작업
 *   <li>REJECT: 반려 작업
 * </ul>
 */
@Builder
public record AuditLogResponse(
    /* 로그 ID */
    Long id,

    /* 사용자 ID */
    Long userId,

    /* 사용자 로그인 ID */
    String userLoginId,

    /* 액션 유형 (LOGIN, LOGOUT, CREATE, UPDATE, DELETE, APPROVE 등) */
    String action,

    /* 대상 엔티티 타입 (USER, PRODUCT, PURCHASE_ORDER 등) */
    String entityType,

    /* 대상 엔티티 ID */
    Long entityId,

    /* 변경 전 값 (JSON) */
    String beforeValue,

    /* 변경 후 값 (JSON) */
    String afterValue,

    /* 설명 */
    String description,

    /* IP 주소 */
    String ipAddress,

    /* User Agent */
    String userAgent,

    /* 발생 일시 */
    LocalDateTime createdAt) {}
