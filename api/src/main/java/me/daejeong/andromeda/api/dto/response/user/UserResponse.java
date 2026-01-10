package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import lombok.Builder;

/* 사용자 응답 DTO */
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
