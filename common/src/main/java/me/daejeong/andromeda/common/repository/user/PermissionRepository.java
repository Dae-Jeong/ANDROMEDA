package me.daejeong.andromeda.common.repository.user;

import java.util.List;
import me.daejeong.andromeda.common.domain.user.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

/** 권한 Repository */
public interface PermissionRepository extends JpaRepository<Permission, String> {

  /** 카테고리별 권한 목록 조회 */
  List<Permission> findByCategory(String category);
}
