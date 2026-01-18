package me.daejeong.andromeda.common.service.user.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.user.AssignWarehousesCommand;
import me.daejeong.andromeda.common.dto.user.AuditLogInfo;
import me.daejeong.andromeda.common.dto.user.ChangePasswordCommand;
import me.daejeong.andromeda.common.dto.user.ChangeRoleCommand;
import me.daejeong.andromeda.common.dto.user.CreateUserCommand;
import me.daejeong.andromeda.common.dto.user.UpdateUserCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.dto.user.UserSearchCondition;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import me.daejeong.andromeda.common.service.user.UserService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 사용자 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

  private final UserRepository userRepository;

  @Override
  public List<UserInfo> getUsers(
      UserSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public UserInfo getUser(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public UserInfo createUser(CreateUserCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public UserInfo updateUser(Long id, UpdateUserCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteUser(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void changePassword(Long id, ChangePasswordCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public UserInfo changeRole(Long id, ChangeRoleCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<AuditLogInfo> getAuditLogs(Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public UserInfo assignWarehouses(
      Long id, AssignWarehousesCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
