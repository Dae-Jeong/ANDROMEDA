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
import me.daejeong.andromeda.common.support.PasswordEncoder;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 인증 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  // TODO: JWT 토큰 발급/검증 로직은 별도 컴포넌트로 분리 예정
  private static final String TOKEN_TYPE = "Bearer";
  private static final Long ACCESS_TOKEN_EXPIRES_IN = 3600L; // 1시간

  @Override
  @Transactional
  public LoginInfo login(LoginCommand command) {
    // 사용자 조회
    var user =
        userRepository
            .findByLoginId(command.loginId())
            .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_001));

    // 비밀번호 검증
    if (!passwordEncoder.matches(command.password(), user.getPassword())) {
      throw new BusinessException(ErrorCode.AUTH_001);
    }

    // 비활성화된 사용자 확인
    if (!user.getActive()) {
      throw new BusinessException(ErrorCode.AUTH_001);
    }

    // 마지막 로그인 시간 업데이트
    user.recordLogin();

    // TODO: 실제 JWT 토큰 발급 로직 구현 필요
    var accessToken = "access_token_" + user.getId();
    var refreshToken = "refresh_token_" + user.getId();

    return LoginInfo.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .tokenType(TOKEN_TYPE)
        .expiresIn(ACCESS_TOKEN_EXPIRES_IN)
        .user(toInfo(user))
        .build();
  }

  @Override
  @Transactional
  public void logout(ServiceContext context) {
    // 사용자 존재 확인
    var user =
        userRepository
            .findById(context.userId())
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    // TODO: 토큰 블랙리스트 처리 또는 세션 무효화 로직 구현 필요
    // 현재는 사용자 존재 확인만 수행
  }

  @Override
  public TokenInfo refresh(RefreshTokenCommand command) {
    // TODO: 실제 JWT Refresh Token 검증 로직 구현 필요
    // 현재는 간단한 검증만 수행
    if (command.refreshToken() == null || command.refreshToken().isBlank()) {
      throw new BusinessException(ErrorCode.AUTH_003);
    }

    // TODO: Refresh Token에서 사용자 ID 추출 및 검증
    // 임시로 토큰 형식 검증
    if (!command.refreshToken().startsWith("refresh_token_")) {
      throw new BusinessException(ErrorCode.AUTH_003);
    }

    // TODO: 실제 JWT 토큰 재발급 로직 구현 필요
    var newAccessToken = "new_access_token_" + System.currentTimeMillis();
    var newRefreshToken = "new_refresh_token_" + System.currentTimeMillis();

    return TokenInfo.builder()
        .accessToken(newAccessToken)
        .refreshToken(newRefreshToken)
        .tokenType(TOKEN_TYPE)
        .expiresIn(ACCESS_TOKEN_EXPIRES_IN)
        .build();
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
