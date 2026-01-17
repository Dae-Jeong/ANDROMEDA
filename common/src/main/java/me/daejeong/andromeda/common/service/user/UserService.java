package me.daejeong.andromeda.common.service.user;

import java.util.List;
import me.daejeong.andromeda.common.dto.user.AssignWarehousesCommand;
import me.daejeong.andromeda.common.dto.user.AuditLogInfo;
import me.daejeong.andromeda.common.dto.user.ChangePasswordCommand;
import me.daejeong.andromeda.common.dto.user.ChangeRoleCommand;
import me.daejeong.andromeda.common.dto.user.CreateUserCommand;
import me.daejeong.andromeda.common.dto.user.UpdateUserCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.dto.user.UserSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 사용자 서비스 */
public interface UserService {

  /** 사용자 목록 조회 */
  List<UserInfo> getUsers(UserSearchCondition condition, PageRequest page, ServiceContext context);

  /** 사용자 상세 조회 */
  UserInfo getUser(Long id, ServiceContext context);

  /** 사용자 생성 */
  UserInfo createUser(CreateUserCommand command, ServiceContext context);

  /** 사용자 수정 */
  UserInfo updateUser(Long id, UpdateUserCommand command, ServiceContext context);

  /** 사용자 삭제 */
  void deleteUser(Long id, ServiceContext context);

  /** 비밀번호 변경 */
  void changePassword(Long id, ChangePasswordCommand command, ServiceContext context);

  /** 역할 변경 */
  UserInfo changeRole(Long id, ChangeRoleCommand command, ServiceContext context);

  /** 감사 로그 조회 */
  List<AuditLogInfo> getAuditLogs(Long id, PageRequest page, ServiceContext context);

  /** 사용자 접근 가능 창고 할당 */
  UserInfo assignWarehouses(Long id, AssignWarehousesCommand command, ServiceContext context);
}
