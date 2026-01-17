package me.daejeong.andromeda.api.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.user.UserDocs;
import me.daejeong.andromeda.api.dto.request.user.ChangePasswordRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangeRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateUserRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateUserRequest;
import me.daejeong.andromeda.api.dto.response.user.AuditLogResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.UserSearchCriteria;
import me.daejeong.andromeda.api.mapper.user.UserMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 사용자 관리 API */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "사용자", description = "사용자 CRUD, 비밀번호 변경, 역할 변경, 활동 이력 조회")
public class UserController {

  private final UserService userService;
  private final UserMapper userMapper;

  @ApiDocs(UserDocs.GetUsers.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<UserResponse>>> getUsers(
      @ModelAttribute UserSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = userMapper.toCondition(criteria);
    var pageRequest = userMapper.toPageRequest(page);
    var serviceContext = userMapper.toServiceContext(context);
    var users = userService.getUsers(condition, pageRequest, serviceContext);
    return ApiResponse.ok(userMapper.toUserResponseList(users));
  }

  @ApiDocs(UserDocs.GetUser.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<UserResponse>> getUser(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    var user = userService.getUser(id, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(user));
  }

  @ApiDocs(UserDocs.CreateUser.class)
  @PostMapping
  public ResponseEntity<ApiBody<UserResponse>> createUser(
      @RequestBody @Valid CreateUserRequest request, @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var user = userService.createUser(command, serviceContext);
    return ApiResponse.created(userMapper.toResponse(user));
  }

  @ApiDocs(UserDocs.UpdateUser.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<UserResponse>> updateUser(
      @PathVariable Long id,
      @RequestBody @Valid UpdateUserRequest request,
      @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var user = userService.updateUser(id, command, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(user));
  }

  @ApiDocs(UserDocs.DeleteUser.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    userService.deleteUser(id, serviceContext);
    return ApiResponse.noContent();
  }

  // TODO: @ApiDocs 추가 필요
  @PatchMapping("/{id}/password")
  public ResponseEntity<ApiBody<Void>> changePassword(
      @PathVariable Long id,
      @RequestBody @Valid ChangePasswordRequest request,
      @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    userService.changePassword(id, command, serviceContext);
    return ApiResponse.ok(null);
  }

  // TODO: @ApiDocs 추가 필요
  @PatchMapping("/{id}/role")
  public ResponseEntity<ApiBody<UserResponse>> changeRole(
      @PathVariable Long id,
      @RequestBody @Valid ChangeRoleRequest request,
      @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var user = userService.changeRole(id, command, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(user));
  }

  // TODO: @ApiDocs 추가 필요
  @GetMapping("/{id}/audit-logs")
  public ResponseEntity<ApiBody<List<AuditLogResponse>>> getAuditLogs(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = userMapper.toPageRequest(page);
    var serviceContext = userMapper.toServiceContext(context);
    var auditLogs = userService.getAuditLogs(id, pageRequest, serviceContext);
    return ApiResponse.ok(userMapper.toAuditLogResponseList(auditLogs));
  }
}
