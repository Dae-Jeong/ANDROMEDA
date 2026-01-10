package me.daejeong.andromeda.api.dto.response.product;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/* 카테고리 응답 DTO */
@Builder
public record CategoryResponse(
    /* 카테고리 ID */
    Long id,

    /* 카테고리 코드 */
    String code,

    /* 카테고리 이름 */
    String name,

    /* 상위 카테고리 ID */
    Long parentCategoryId,

    /* 상위 카테고리 이름 */
    String parentCategoryName,

    /* 설명 */
    String description,

    /* 활성 여부 */
    Boolean active,

    /* 하위 카테고리 목록 (계층 조회 시) */
    List<CategoryResponse> children,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
