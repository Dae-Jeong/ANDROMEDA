package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;

/**
 * 사용자 응답 DTO
 *
 * <p>GET /auth/me 응답에도 사용됨
 *
 * <p>warehouses: 사용자가 접근 가능한 창고 목록 (X-Warehouse-Id 헤더 선택 시 사용)
 */
@Builder
public record UserResponse(
    /* 사용자 ID */
    Long id,

    /* 로그인 ID */
    String loginId,

    /* 사용자 이름 */
    String name,

    /* 이메일 */
    String email,

    /* 전화번호 */
    String phone,

    /* 부서 정보 */
    DepartmentResponse department,

    /* 역할 정보 */
    RoleResponse role,

    /* 접근 가능한 창고 목록 */
    List<WarehouseResponse> warehouses,

    /* 활성 여부 */
    Boolean active,

    /* 마지막 로그인 시각 */
    LocalDateTime lastLoginAt,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
