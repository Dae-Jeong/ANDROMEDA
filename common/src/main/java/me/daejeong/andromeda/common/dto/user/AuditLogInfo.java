package me.daejeong.andromeda.common.dto.user;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 사용자 활동 이력 정보
 *
 * @param id 로그 ID
 * @param userId 사용자 ID
 * @param userLoginId 사용자 로그인 ID
 * @param action 액션 유형 (LOGIN, LOGOUT, CREATE, UPDATE, DELETE, APPROVE 등)
 * @param entityType 대상 엔티티 타입 (USER, PRODUCT, PURCHASE_ORDER 등)
 * @param entityId 대상 엔티티 ID
 * @param beforeValue 변경 전 값 (JSON)
 * @param afterValue 변경 후 값 (JSON)
 * @param description 설명
 * @param ipAddress IP 주소
 * @param userAgent User Agent
 * @param createdAt 발생 일시
 */
@Builder
public record AuditLogInfo(
    Long id,
    Long userId,
    String userLoginId,
    String action,
    String entityType,
    Long entityId,
    String beforeValue,
    String afterValue,
    String description,
    String ipAddress,
    String userAgent,
    LocalDateTime createdAt) {}
