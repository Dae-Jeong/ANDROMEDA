package me.daejeong.andromeda.api.mapper.user;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.user.AssignWarehousesRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangePasswordRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangeRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateDepartmentRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateUserRequest;
import me.daejeong.andromeda.api.dto.request.user.LoginRequest;
import me.daejeong.andromeda.api.dto.request.user.RefreshTokenRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateDepartmentRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRolePermissionsRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateUserRequest;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.response.user.AuditLogResponse;
import me.daejeong.andromeda.api.dto.response.user.DepartmentResponse;
import me.daejeong.andromeda.api.dto.response.user.LoginResponse;
import me.daejeong.andromeda.api.dto.response.user.PermissionResponse;
import me.daejeong.andromeda.api.dto.response.user.RoleResponse;
import me.daejeong.andromeda.api.dto.response.user.TokenResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.DepartmentSearchCriteria;
import me.daejeong.andromeda.api.dto.search.RoleSearchCriteria;
import me.daejeong.andromeda.api.dto.search.UserSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.dto.user.AssignWarehousesCommand;
import me.daejeong.andromeda.common.dto.user.AuditLogInfo;
import me.daejeong.andromeda.common.dto.user.ChangePasswordCommand;
import me.daejeong.andromeda.common.dto.user.ChangeRoleCommand;
import me.daejeong.andromeda.common.dto.user.CreateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.CreateRoleCommand;
import me.daejeong.andromeda.common.dto.user.CreateUserCommand;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.DepartmentSearchCondition;
import me.daejeong.andromeda.common.dto.user.LoginCommand;
import me.daejeong.andromeda.common.dto.user.LoginInfo;
import me.daejeong.andromeda.common.dto.user.PermissionInfo;
import me.daejeong.andromeda.common.dto.user.RefreshTokenCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.RoleSearchCondition;
import me.daejeong.andromeda.common.dto.user.TokenInfo;
import me.daejeong.andromeda.common.dto.user.UpdateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRoleCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRolePermissionsCommand;
import me.daejeong.andromeda.common.dto.user.UpdateUserCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.dto.user.UserSearchCondition;
import me.daejeong.andromeda.common.dto.user.WarehouseInfo;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Component;

/** User API DTO <-> Service DTO 변환 매퍼 */
@Component
public class UserMapper {

  // ===== Request -> Command (Auth) =====

  public LoginCommand toCommand(LoginRequest request) {
    return LoginCommand.builder()
        .loginId(request.loginId())
        .password(request.password())
        .forceLogout(request.forceLogout())
        .build();
  }

  public RefreshTokenCommand toCommand(RefreshTokenRequest request) {
    return RefreshTokenCommand.builder().refreshToken(request.refreshToken()).build();
  }

  // ===== Request -> Command (User) =====

  public CreateUserCommand toCommand(CreateUserRequest request) {
    return CreateUserCommand.builder()
        .loginId(request.loginId())
        .password(request.password())
        .name(request.name())
        .email(request.email())
        .phone(request.phone())
        .departmentId(request.departmentId())
        .roleId(request.roleId())
        .build();
  }

  public UpdateUserCommand toCommand(UpdateUserRequest request) {
    return UpdateUserCommand.builder()
        .name(request.name())
        .email(request.email())
        .phone(request.phone())
        .departmentId(request.departmentId())
        .active(request.active())
        .build();
  }

  public ChangePasswordCommand toCommand(ChangePasswordRequest request) {
    return ChangePasswordCommand.builder()
        .currentPassword(request.currentPassword())
        .newPassword(request.newPassword())
        .build();
  }

  public ChangeRoleCommand toCommand(ChangeRoleRequest request) {
    return ChangeRoleCommand.builder().roleId(request.roleId()).build();
  }

  public AssignWarehousesCommand toCommand(AssignWarehousesRequest request) {
    return AssignWarehousesCommand.builder().warehouseIds(request.warehouseIds()).build();
  }

  // ===== Request -> Command (Role) =====

  public CreateRoleCommand toCommand(CreateRoleRequest request) {
    return CreateRoleCommand.builder()
        .code(request.code())
        .name(request.name())
        .description(request.description())
        .build();
  }

  public UpdateRoleCommand toCommand(UpdateRoleRequest request) {
    return UpdateRoleCommand.builder()
        .name(request.name())
        .description(request.description())
        .active(request.active())
        .build();
  }

  public UpdateRolePermissionsCommand toCommand(UpdateRolePermissionsRequest request) {
    return UpdateRolePermissionsCommand.builder().permissions(request.permissions()).build();
  }

  // ===== Request -> Command (Department) =====

  public CreateDepartmentCommand toCommand(CreateDepartmentRequest request) {
    return CreateDepartmentCommand.builder()
        .code(request.code())
        .name(request.name())
        .parentDepartmentId(request.parentDepartmentId())
        .description(request.description())
        .build();
  }

  public UpdateDepartmentCommand toCommand(UpdateDepartmentRequest request) {
    return UpdateDepartmentCommand.builder()
        .name(request.name())
        .parentDepartmentId(request.parentDepartmentId())
        .description(request.description())
        .active(request.active())
        .build();
  }

  // ===== SearchCriteria -> SearchCondition =====

  public UserSearchCondition toCondition(UserSearchCriteria criteria) {
    return UserSearchCondition.builder()
        .name(criteria.name())
        .email(criteria.email())
        .loginId(criteria.loginId())
        .departmentId(criteria.departmentId())
        .roleId(criteria.roleId())
        .active(criteria.active())
        .build();
  }

  public RoleSearchCondition toCondition(RoleSearchCriteria criteria) {
    return RoleSearchCondition.builder()
        .code(criteria.code())
        .name(criteria.name())
        .active(criteria.active())
        .build();
  }

  public DepartmentSearchCondition toCondition(DepartmentSearchCriteria criteria) {
    return DepartmentSearchCondition.builder()
        .code(criteria.code())
        .name(criteria.name())
        .parentId(criteria.parentId())
        .rootOnly(criteria.rootOnly())
        .active(criteria.active())
        .build();
  }

  // ===== Common Conversions =====

  public PageRequest toPageRequest(CursorPageRequest page) {
    return PageRequest.of(page.cursor(), page.limit(), page.sort());
  }

  public ServiceContext toServiceContext(RequestContext context) {
    return ServiceContext.of(context.userId(), context.warehouseId());
  }

  // ===== Info -> Response (Auth) =====

  public LoginResponse toResponse(LoginInfo info) {
    return LoginResponse.builder()
        .accessToken(info.accessToken())
        .refreshToken(info.refreshToken())
        .tokenType(info.tokenType())
        .expiresIn(info.expiresIn())
        .user(toResponse(info.user()))
        .build();
  }

  public TokenResponse toResponse(TokenInfo info) {
    return TokenResponse.builder()
        .accessToken(info.accessToken())
        .refreshToken(info.refreshToken())
        .tokenType(info.tokenType())
        .expiresIn(info.expiresIn())
        .build();
  }

  // ===== Info -> Response (User) =====

  public UserResponse toResponse(UserInfo info) {
    if (info == null) return null;
    return UserResponse.builder()
        .id(info.id())
        .loginId(info.loginId())
        .name(info.name())
        .email(info.email())
        .phone(info.phone())
        .department(toResponse(info.department()))
        .role(toResponse(info.role()))
        .warehouses(toWarehouseResponseList(info.warehouses()))
        .active(info.active())
        .lastLoginAt(info.lastLoginAt())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<UserResponse> toUserResponseList(List<UserInfo> infoList) {
    if (infoList == null) return null;
    return infoList.stream().map(this::toResponse).toList();
  }

  public AuditLogResponse toResponse(AuditLogInfo info) {
    if (info == null) return null;
    return AuditLogResponse.builder()
        .id(info.id())
        .userId(info.userId())
        .userLoginId(info.userLoginId())
        .action(info.action())
        .entityType(info.entityType())
        .entityId(info.entityId())
        .beforeValue(info.beforeValue())
        .afterValue(info.afterValue())
        .description(info.description())
        .ipAddress(info.ipAddress())
        .userAgent(info.userAgent())
        .createdAt(info.createdAt())
        .build();
  }

  public List<AuditLogResponse> toAuditLogResponseList(List<AuditLogInfo> infoList) {
    if (infoList == null) return null;
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (Role) =====

  public RoleResponse toResponse(RoleInfo info) {
    if (info == null) return null;
    return RoleResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .description(info.description())
        .permissions(info.permissions())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<RoleResponse> toRoleResponseList(List<RoleInfo> infoList) {
    if (infoList == null) return null;
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (Department) =====

  public DepartmentResponse toResponse(DepartmentInfo info) {
    if (info == null) return null;
    return DepartmentResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .parentDepartmentId(info.parentDepartmentId())
        .parentDepartmentName(info.parentDepartmentName())
        .description(info.description())
        .active(info.active())
        .children(toDepartmentResponseList(info.children()))
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<DepartmentResponse> toDepartmentResponseList(List<DepartmentInfo> infoList) {
    if (infoList == null) return null;
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (Permission) =====

  public PermissionResponse toResponse(PermissionInfo info) {
    if (info == null) return null;
    return PermissionResponse.builder()
        .code(info.code())
        .name(info.name())
        .description(info.description())
        .category(info.category())
        .build();
  }

  public List<PermissionResponse> toPermissionResponseList(List<PermissionInfo> infoList) {
    if (infoList == null) return null;
    return infoList.stream().map(this::toResponse).toList();
  }

  // ===== Info -> Response (Warehouse) =====

  public WarehouseResponse toResponse(WarehouseInfo info) {
    if (info == null) return null;
    return WarehouseResponse.builder()
        .id(info.id())
        .code(info.code())
        .name(info.name())
        .address(info.address())
        .description(info.description())
        .active(info.active())
        .createdAt(info.createdAt())
        .createdBy(info.createdBy())
        .updatedAt(info.updatedAt())
        .updatedBy(info.updatedBy())
        .build();
  }

  public List<WarehouseResponse> toWarehouseResponseList(List<WarehouseInfo> infoList) {
    if (infoList == null) return null;
    return infoList.stream().map(this::toResponse).toList();
  }
}
