package me.daejeong.andromeda.common.dto.product;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 카테고리 정보
 *
 * @param id 카테고리 ID
 * @param code 카테고리 코드
 * @param name 카테고리 이름
 * @param parentCategoryId 상위 카테고리 ID
 * @param parentCategoryName 상위 카테고리 이름
 * @param description 설명
 * @param active 활성 여부
 * @param children 하위 카테고리 목록
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record CategoryInfo(
    Long id,
    String code,
    String name,
    Long parentCategoryId,
    String parentCategoryName,
    String description,
    Boolean active,
    List<CategoryInfo> children,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
