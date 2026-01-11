package me.daejeong.andromeda.api.controller.user;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.user.ChangePasswordRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangeRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateUserRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateUserRequest;
import me.daejeong.andromeda.api.dto.response.user.AuditLogResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.UserSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 사용자 관리 API
 *
 * <p>사용자 CRUD, 비밀번호 변경, 역할 변경, 활동 이력 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

  // private final UserService userService;

  /**
   * 사용자 목록 조회
   *
   * @param criteria 검색 조건 (name, email, departmentId, status)
   * @param page 페이지네이션 (cursor, limit, sort)
   * @param context 요청 컨텍스트
   * @return 사용자 목록
   */
  @GetMapping
  public ApiResponse<List<UserResponse>> getUsers(
      @ModelAttribute UserSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // return userService.getUsers(criteria, page, context);
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 사용자 상세 조회
   *
   * @param id 사용자 ID
   * @param context 요청 컨텍스트
   * @return 사용자 상세 정보
   */
  @GetMapping("/{id}")
  public ApiResponse<UserResponse> getUser(@PathVariable Long id, @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // return ApiResponse.of(userService.getUser(id, context));
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 사용자 생성
   *
   * @param request 사용자 생성 요청
   * @param context 요청 컨텍스트
   * @return 생성된 사용자 정보
   */
  @PostMapping
  public ApiResponse<UserResponse> createUser(
      @RequestBody @Valid CreateUserRequest request, @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // return ApiResponse.of(userService.createUser(request, context));
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 사용자 수정 (부분 수정)
   *
   * @param id 사용자 ID
   * @param request 사용자 수정 요청
   * @param context 요청 컨텍스트
   * @return 수정된 사용자 정보
   */
  @PatchMapping("/{id}")
  public ApiResponse<UserResponse> updateUser(
      @PathVariable Long id,
      @RequestBody @Valid UpdateUserRequest request,
      @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // return ApiResponse.of(userService.updateUser(id, request, context));
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 사용자 삭제 (soft delete)
   *
   * @param id 사용자 ID
   * @param context 요청 컨텍스트
   * @return 성공 응답
   */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteUser(@PathVariable Long id, @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // userService.deleteUser(id, context);
    // return ApiResponse.ok();
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 비밀번호 변경
   *
   * @param id 사용자 ID
   * @param request 비밀번호 변경 요청
   * @param context 요청 컨텍스트
   * @return 성공 응답
   */
  @PatchMapping("/{id}/password")
  public ApiResponse<Void> changePassword(
      @PathVariable Long id,
      @RequestBody @Valid ChangePasswordRequest request,
      @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // userService.changePassword(id, request, context);
    // return ApiResponse.ok();
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 역할 변경
   *
   * @param id 사용자 ID
   * @param request 역할 변경 요청
   * @param context 요청 컨텍스트
   * @return 수정된 사용자 정보
   */
  @PatchMapping("/{id}/role")
  public ApiResponse<UserResponse> changeRole(
      @PathVariable Long id,
      @RequestBody @Valid ChangeRoleRequest request,
      @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // return ApiResponse.of(userService.changeRole(id, request, context));
    throw new UnsupportedOperationException("UserService 구현 필요");
  }

  /**
   * 사용자 활동 이력 조회
   *
   * @param id 사용자 ID
   * @param page 페이지네이션 (cursor, limit, sort)
   * @param context 요청 컨텍스트
   * @return 활동 이력 목록
   */
  @GetMapping("/{id}/audit-logs")
  public ApiResponse<List<AuditLogResponse>> getAuditLogs(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    // TODO: UserService 구현 후 연결
    // return userService.getAuditLogs(id, page, context);
    throw new UnsupportedOperationException("UserService 구현 필요");
  }
}
