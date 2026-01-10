package me.daejeong.andromeda.api.dto.response.user;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/* 부서 응답 DTO */
@Builder
public record DepartmentResponse(
    /* 부서 ID */
    Long id,

    /* 부서 코드 */
    String code,

    /* 부서 이름 */
    String name,

    /* 상위 부서 ID */
    Long parentDepartmentId,

    /* 상위 부서 이름 */
    String parentDepartmentName,

    /* 설명 */
    String description,

    /* 활성 여부 */
    Boolean active,

    /* 하위 부서 목록 (계층 조회 시) */
    List<DepartmentResponse> children,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
