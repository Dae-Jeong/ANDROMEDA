package me.daejeong.andromeda.common.repository.user;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.user.Role;
import org.springframework.data.jpa.repository.JpaRepository;

/** 역할 Repository */
public interface RoleRepository extends JpaRepository<Role, Long> {

  /** 역할 코드로 조회 */
  Optional<Role> findByCode(String code);

  /** 역할명으로 조회 */
  Optional<Role> findByName(String name);

  /** 역할 코드 존재 여부 확인 */
  boolean existsByCode(String code);

  /** 역할명 존재 여부 확인 */
  boolean existsByName(String name);
}
