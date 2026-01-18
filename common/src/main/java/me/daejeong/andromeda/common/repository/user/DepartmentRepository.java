package me.daejeong.andromeda.common.repository.user;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.user.Department;
import org.springframework.data.jpa.repository.JpaRepository;

/** 부서 Repository */
public interface DepartmentRepository extends JpaRepository<Department, Long> {

  /** 부서 코드로 조회 */
  Optional<Department> findByCode(String code);

  /** 부서 코드 존재 여부 확인 */
  boolean existsByCode(String code);

  /** 상위 부서 ID로 하위 부서 조회 */
  List<Department> findByParentDepartmentId(Long parentId);

  /** 상위 부서가 없는 최상위 부서 조회 */
  List<Department> findByParentDepartmentIsNull();

  /** 하위 부서 존재 여부 확인 */
  boolean existsByParentDepartmentId(Long parentId);
}
