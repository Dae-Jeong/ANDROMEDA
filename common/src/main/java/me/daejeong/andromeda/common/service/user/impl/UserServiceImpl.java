package me.daejeong.andromeda.common.service.user.impl;

import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.domain.user.User;
import me.daejeong.andromeda.common.dto.user.AssignWarehousesCommand;
import me.daejeong.andromeda.common.dto.user.AuditLogInfo;
import me.daejeong.andromeda.common.dto.user.ChangePasswordCommand;
import me.daejeong.andromeda.common.dto.user.ChangeRoleCommand;
import me.daejeong.andromeda.common.dto.user.CreateUserCommand;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.UpdateUserCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.dto.user.UserSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.user.DepartmentRepository;
import me.daejeong.andromeda.common.repository.user.RoleRepository;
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
  private final RoleRepository roleRepository;
  private final DepartmentRepository departmentRepository;

  @Override
  public List<UserInfo> getUsers(
      UserSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public UserInfo getUser(Long id, ServiceContext context) {
    var user =
        userRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    return toInfo(user);
  }

  @Override
  @Transactional
  public UserInfo createUser(CreateUserCommand command, ServiceContext context) {
    // 로그인 ID 중복 검증
    if (userRepository.existsByLoginId(command.loginId())) {
      throw new BusinessException(ErrorCode.USER_002);
    }

    // 이메일 중복 검증
    if (userRepository.existsByEmail(command.email())) {
      throw new BusinessException(ErrorCode.USER_003);
    }

    // 역할 조회
    Role role = null;
    if (command.roleId() != null) {
      role =
          roleRepository
              .findById(command.roleId())
              .orElseThrow(() -> new BusinessException(ErrorCode.USER_006));
    }

    // 부서 조회
    Department department = null;
    if (command.departmentId() != null) {
      department =
          departmentRepository
              .findById(command.departmentId())
              .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));
    }

    var user =
        User.builder()
            .loginId(command.loginId())
            .password(command.password()) // TODO: 비밀번호 암호화 적용 필요
            .name(command.name())
            .email(command.email())
            .phone(command.phone())
            .role(role)
            .department(department)
            .createdBy(context.userId())
            .build();

    var saved = userRepository.save(user);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public UserInfo updateUser(Long id, UpdateUserCommand command, ServiceContext context) {
    var user =
        userRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    // 부서 조회
    Department department = null;
    if (command.departmentId() != null) {
      department =
          departmentRepository
              .findById(command.departmentId())
              .orElseThrow(() -> new BusinessException(ErrorCode.USER_009));
    }

    user.update(command.name(), command.email(), command.phone(), department, context.userId());

    return toInfo(user);
  }

  @Override
  @Transactional
  public void deleteUser(Long id, ServiceContext context) {
    var user =
        userRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    user.deactivate(context.userId());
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

  private UserInfo toInfo(User user) {
    return UserInfo.builder()
        .id(user.getId())
        .loginId(user.getLoginId())
        .name(user.getName())
        .email(user.getEmail())
        .phone(user.getPhone())
        .department(user.getDepartment() != null ? toDepartmentInfo(user.getDepartment()) : null)
        .role(user.getRole() != null ? toRoleInfo(user.getRole()) : null)
        .warehouses(Collections.emptyList())
        .active(user.getActive())
        .lastLoginAt(user.getLastLoginAt())
        .createdAt(user.getCreatedAt())
        .createdBy(user.getCreatedBy())
        .updatedAt(user.getUpdatedAt())
        .updatedBy(user.getUpdatedBy())
        .build();
  }

  private DepartmentInfo toDepartmentInfo(Department department) {
    return DepartmentInfo.builder()
        .id(department.getId())
        .code(department.getCode())
        .name(department.getName())
        .parentDepartmentId(
            department.getParentDepartment() != null
                ? department.getParentDepartment().getId()
                : null)
        .parentDepartmentName(
            department.getParentDepartment() != null
                ? department.getParentDepartment().getName()
                : null)
        .description(department.getDescription())
        .active(department.getActive())
        .createdAt(department.getCreatedAt())
        .createdBy(department.getCreatedBy())
        .updatedAt(department.getUpdatedAt())
        .updatedBy(department.getUpdatedBy())
        .build();
  }

  private RoleInfo toRoleInfo(Role role) {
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
