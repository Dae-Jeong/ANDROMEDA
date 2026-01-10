package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Builder;

/**
 * 역할 응답 DTO
 *
 * <p>Hierarchical Permission 구조:
 *
 * <pre>{@code
 * "permissions": {
 *   "user": ["READ", "CREATE", "UPDATE", "DELETE"],
 *   "product": ["READ", "CREATE"],
 *   "inventory": ["READ"],
 *   "purchaseOrder": ["*"]  // 와일드카드: 모든 액션 허용
 * }
 * }</pre>
 *
 * <p>프론트엔드 권한 체크:
 *
 * <pre>{@code
 * function can(permissions, domain, action) {
 *   const actions = permissions[domain];
 *   if (!actions) return false;
 *   return actions.includes('*') || actions.includes(action);
 * }
 * }</pre>
 */
@Builder
public record RoleResponse(
    /* 역할 ID */
    Long id,

    /* 역할 코드 */
    String code,

    /* 역할 이름 */
    String name,

    /* 설명 */
    String description,

    /* 도메인별 권한 (Hierarchical Permission) */
    Map<String, List<String>> permissions,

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
