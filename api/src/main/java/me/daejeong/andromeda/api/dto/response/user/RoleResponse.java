package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/* 역할 응답 DTO */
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

    /* 권한 목록 */
    List<String> permissions,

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
