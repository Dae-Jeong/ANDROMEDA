package me.daejeong.andromeda.common.dto.user;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 부서 정보
 *
 * @param id 부서 ID
 * @param code 부서 코드
 * @param name 부서 이름
 * @param parentDepartmentId 상위 부서 ID
 * @param parentDepartmentName 상위 부서 이름
 * @param description 설명
 * @param active 활성 여부
 * @param children 하위 부서 목록 (계층 조회 시)
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record DepartmentInfo(
    Long id,
    String code,
    String name,
    Long parentDepartmentId,
    String parentDepartmentName,
    String description,
    Boolean active,
    List<DepartmentInfo> children,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
