package me.daejeong.andromeda.api.service.user;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.user.AssignWarehousesRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangePasswordRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangeRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateUserRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateUserRequest;
import me.daejeong.andromeda.api.dto.response.user.AuditLogResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.UserSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 사용자 서비스 */
public interface UserService {

  /** 사용자 목록 조회 */
  List<UserResponse> getUsers(
      UserSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 사용자 상세 조회 */
  UserResponse getUser(Long id, RequestContext context);

  /** 사용자 생성 */
  UserResponse createUser(CreateUserRequest request, RequestContext context);

  /** 사용자 수정 */
  UserResponse updateUser(Long id, UpdateUserRequest request, RequestContext context);

  /** 사용자 삭제 */
  void deleteUser(Long id, RequestContext context);

  /** 비밀번호 변경 */
  void changePassword(Long id, ChangePasswordRequest request, RequestContext context);

  /** 역할 변경 */
  UserResponse changeRole(Long id, ChangeRoleRequest request, RequestContext context);

  /** 감사 로그 조회 */
  List<AuditLogResponse> getAuditLogs(Long id, CursorPageRequest page, RequestContext context);

  /** 사용자 접근 가능 창고 할당 */
  UserResponse assignWarehouses(Long id, AssignWarehousesRequest request, RequestContext context);
}
