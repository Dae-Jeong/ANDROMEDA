package me.daejeong.andromeda.api.service.user;

import java.util.List;
import java.util.Map;
import me.daejeong.andromeda.api.dto.request.user.CreateRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRolePermissionsRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRoleRequest;
import me.daejeong.andromeda.api.dto.response.user.RoleResponse;
import me.daejeong.andromeda.api.dto.search.RoleSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 역할 서비스 */
public interface RoleService {

  /** 역할 목록 조회 */
  List<RoleResponse> getRoles(
      RoleSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 역할 상세 조회 */
  RoleResponse getRole(Long id, RequestContext context);

  /** 역할 생성 */
  RoleResponse createRole(CreateRoleRequest request, RequestContext context);

  /** 역할 수정 */
  RoleResponse updateRole(Long id, UpdateRoleRequest request, RequestContext context);

  /** 역할 삭제 */
  void deleteRole(Long id, RequestContext context);

  /** 역할 권한 조회 */
  Map<String, List<String>> getRolePermissions(Long id, RequestContext context);

  /** 역할 권한 수정 */
  RoleResponse updateRolePermissions(
      Long id, UpdateRolePermissionsRequest request, RequestContext context);
}
