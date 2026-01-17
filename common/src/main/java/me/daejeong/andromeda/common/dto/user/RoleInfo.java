package me.daejeong.andromeda.common.dto.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.Builder;

/**
 * 역할 정보
 *
 * @param id 역할 ID
 * @param code 역할 코드
 * @param name 역할 이름
 * @param description 설명
 * @param permissions 도메인별 권한 (Hierarchical Permission)
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record RoleInfo(
    Long id,
    String code,
    String name,
    String description,
    Map<String, List<String>> permissions,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
