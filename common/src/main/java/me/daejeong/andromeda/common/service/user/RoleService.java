package me.daejeong.andromeda.common.service.user;

import java.util.List;
import java.util.Map;
import me.daejeong.andromeda.common.dto.user.CreateRoleCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.RoleSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateRoleCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRolePermissionsCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 역할 서비스 */
public interface RoleService {

  /** 역할 목록 조회 */
  List<RoleInfo> getRoles(RoleSearchCondition condition, PageRequest page, ServiceContext context);

  /** 역할 상세 조회 */
  RoleInfo getRole(Long id, ServiceContext context);

  /** 역할 생성 */
  RoleInfo createRole(CreateRoleCommand command, ServiceContext context);

  /** 역할 수정 */
  RoleInfo updateRole(Long id, UpdateRoleCommand command, ServiceContext context);

  /** 역할 삭제 */
  void deleteRole(Long id, ServiceContext context);

  /** 역할 권한 조회 */
  Map<String, List<String>> getRolePermissions(Long id, ServiceContext context);

  /** 역할 권한 수정 */
  RoleInfo updateRolePermissions(
      Long id, UpdateRolePermissionsCommand command, ServiceContext context);
}
