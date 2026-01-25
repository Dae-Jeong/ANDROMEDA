package me.daejeong.andromeda.common.repository.user;

import java.util.List;
import me.daejeong.andromeda.common.domain.user.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;

/** 역할-권한 매핑 Repository */
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {

  /** 역할별 권한 목록 조회 */
  List<RolePermission> findByRoleId(Long roleId);

  /** 역할의 모든 권한 삭제 */
  void deleteByRoleId(Long roleId);

  /** 역할에 특정 권한 존재 여부 확인 */
  boolean existsByRoleIdAndPermission_Code(Long roleId, String permissionCode);
}
