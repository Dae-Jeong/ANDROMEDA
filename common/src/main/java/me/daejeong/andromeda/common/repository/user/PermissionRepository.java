package me.daejeong.andromeda.common.repository.user;

import java.util.List;
import me.daejeong.andromeda.common.domain.user.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

/** 권한 Repository */
public interface PermissionRepository extends JpaRepository<Permission, Long> {

  /** 도메인별 권한 목록 조회 */
  List<Permission> findByDomain(String domain);

  /** 도메인과 액션으로 조회 */
  boolean existsByDomainAndAction(String domain, String action);
}
