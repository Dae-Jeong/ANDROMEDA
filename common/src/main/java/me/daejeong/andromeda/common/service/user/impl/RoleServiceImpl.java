package me.daejeong.andromeda.common.service.user.impl;

import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.dto.user.CreateRoleCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.RoleSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateRoleCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRolePermissionsCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.user.RolePermissionRepository;
import me.daejeong.andromeda.common.repository.user.RoleRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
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
  private final UserRepository userRepository;

  @Override
  public List<RoleInfo> getRoles(
      RoleSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public RoleInfo getRole(Long id, ServiceContext context) {
    var role =
        roleRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_006));

    return toInfo(role);
  }

  @Override
  @Transactional
  public RoleInfo createRole(CreateRoleCommand command, ServiceContext context) {
    // 역할 코드 중복 검증
    if (roleRepository.existsByCode(command.code())) {
      throw new BusinessException(ErrorCode.USER_007);
    }

    var role =
        Role.builder()
            .code(command.code())
            .name(command.name())
            .description(command.description())
            .createdBy(context.userId())
            .build();

    var saved = roleRepository.save(role);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public RoleInfo updateRole(Long id, UpdateRoleCommand command, ServiceContext context) {
    var role =
        roleRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_006));

    role.update(command.name(), command.description(), context.userId());

    return toInfo(role);
  }

  @Override
  @Transactional
  public void deleteRole(Long id, ServiceContext context) {
    var role =
        roleRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_006));

    // 해당 역할을 사용하는 사용자가 있는지 확인
    if (userRepository.existsByRoleId(id)) {
      throw new BusinessException(ErrorCode.USER_008);
    }

    role.deactivate(context.userId());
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

  private RoleInfo toInfo(Role role) {
    return RoleInfo.builder()
        .id(role.getId())
        .code(role.getCode())
        .name(role.getName())
        .description(role.getDescription())
        .active(role.getActive())
        .createdAt(role.getCreatedAt())
        .createdBy(role.getCreatedBy())
        .updatedAt(role.getUpdatedAt())
        .updatedBy(role.getUpdatedBy())
        .build();
  }
}
