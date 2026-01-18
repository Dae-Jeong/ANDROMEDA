package me.daejeong.andromeda.common.service.user.impl;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.user.CreateRoleCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.RoleSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateRoleCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRolePermissionsCommand;
import me.daejeong.andromeda.common.repository.user.RolePermissionRepository;
import me.daejeong.andromeda.common.repository.user.RoleRepository;
import me.daejeong.andromeda.common.service.user.RoleService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 역할 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleServiceImpl implements RoleService {

  private final RoleRepository roleRepository;
  private final RolePermissionRepository rolePermissionRepository;

  @Override
  public List<RoleInfo> getRoles(
      RoleSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public RoleInfo getRole(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public RoleInfo createRole(CreateRoleCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public RoleInfo updateRole(Long id, UpdateRoleCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteRole(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public Map<String, List<String>> getRolePermissions(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public RoleInfo updateRolePermissions(
      Long id, UpdateRolePermissionsCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
