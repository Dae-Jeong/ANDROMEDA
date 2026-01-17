package me.daejeong.andromeda.common.dto.user;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 사용자 정보
 *
 * @param id 사용자 ID
 * @param loginId 로그인 ID
 * @param name 사용자 이름
 * @param email 이메일
 * @param phone 전화번호
 * @param department 부서 정보
 * @param role 역할 정보
 * @param warehouses 접근 가능한 창고 목록
 * @param active 활성 여부
 * @param lastLoginAt 마지막 로그인 시각
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record UserInfo(
    Long id,
    String loginId,
    String name,
    String email,
    String phone,
    DepartmentInfo department,
    RoleInfo role,
    List<WarehouseInfo> warehouses,
    Boolean active,
    LocalDateTime lastLoginAt,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
