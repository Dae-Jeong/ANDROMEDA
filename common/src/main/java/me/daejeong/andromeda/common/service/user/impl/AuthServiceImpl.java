package me.daejeong.andromeda.common.service.user.impl;

import java.util.Collections;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.user.Department;
import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.domain.user.User;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.LoginCommand;
import me.daejeong.andromeda.common.dto.user.LoginInfo;
import me.daejeong.andromeda.common.dto.user.RefreshTokenCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.TokenInfo;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import me.daejeong.andromeda.common.service.user.AuthService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 인증 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;

  @Override
  public LoginInfo login(LoginCommand command) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void logout(ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public TokenInfo refresh(RefreshTokenCommand command) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public UserInfo getCurrentUser(ServiceContext context) {
    var user =
        userRepository
            .findById(context.userId())
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    return toInfo(user);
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
