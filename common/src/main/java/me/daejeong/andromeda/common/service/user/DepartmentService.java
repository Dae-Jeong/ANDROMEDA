package me.daejeong.andromeda.common.service.user;

import java.util.List;
import me.daejeong.andromeda.common.dto.user.CreateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.DepartmentSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 부서 서비스 */
public interface DepartmentService {

  /** 부서 목록 조회 */
  List<DepartmentInfo> getDepartments(
      DepartmentSearchCondition condition, PageRequest page, ServiceContext context);

  /** 부서 상세 조회 */
  DepartmentInfo getDepartment(Long id, ServiceContext context);

  /** 부서 생성 */
  DepartmentInfo createDepartment(CreateDepartmentCommand command, ServiceContext context);

  /** 부서 수정 */
  DepartmentInfo updateDepartment(Long id, UpdateDepartmentCommand command, ServiceContext context);

  /** 부서 삭제 */
  void deleteDepartment(Long id, ServiceContext context);

  /** 하위 부서 조회 */
  List<DepartmentInfo> getChildDepartments(Long id, ServiceContext context);

  /** 부서 소속 사용자 조회 */
  List<UserInfo> getDepartmentUsers(Long id, PageRequest page, ServiceContext context);

  /** 부서 전체 계층 트리 조회 */
  List<DepartmentInfo> getDepartmentTree(ServiceContext context);
}
