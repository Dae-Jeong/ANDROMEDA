package me.daejeong.andromeda.common.repository.user;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

/** 사용자 Repository */
public interface UserRepository extends JpaRepository<User, Long> {

  /** 활성화된 사용자 조회 */
  Optional<User> findByIdAndActiveTrue(Long id);

  /** 로그인 ID로 조회 */
  Optional<User> findByLoginId(String loginId);

  /** 사용자명으로 조회 */
  Optional<User> findByName(String name);

  /** 로그인 ID 존재 여부 확인 */
  boolean existsByLoginId(String loginId);

  /** 사용자명 존재 여부 확인 */
  boolean existsByName(String name);

  /** 이메일 존재 여부 확인 */
  boolean existsByEmail(String email);

  /** 특정 역할을 가진 사용자 존재 여부 확인 */
  boolean existsByRoleId(Long roleId);

  /** 특정 부서 소속 사용자 존재 여부 확인 */
  boolean existsByDepartmentId(Long departmentId);

  /** 부서별 활성 사용자 목록 조회 */
  List<User> findByDepartmentIdAndActiveTrue(Long departmentId);
}
