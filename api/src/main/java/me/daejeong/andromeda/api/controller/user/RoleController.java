package me.daejeong.andromeda.api.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.user.RoleDocs;
import me.daejeong.andromeda.api.dto.request.user.CreateRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRolePermissionsRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRoleRequest;
import me.daejeong.andromeda.api.dto.response.user.RoleResponse;
import me.daejeong.andromeda.api.dto.search.RoleSearchCriteria;
import me.daejeong.andromeda.api.mapper.user.UserMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.user.RoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 역할 및 권한 관리 API
 *
 * <p>역할 CRUD, 권한 조회/교체 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
@Tag(name = "역할", description = "역할 CRUD, 역할별 권한 조회 및 설정")
public class RoleController {

  private final RoleService roleService;
  private final UserMapper userMapper;

  /**
   * 역할 목록 조회
   *
   * @param criteria 검색 조건 (code, name, active)
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 역할 목록
   */
  @ApiDocs(RoleDocs.GetRoles.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<RoleResponse>>> getRoles(
      @ModelAttribute RoleSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = userMapper.toCondition(criteria);
    var pageRequest = userMapper.toPageRequest(page);
    var serviceContext = userMapper.toServiceContext(context);
    var roles = roleService.getRoles(condition, pageRequest, serviceContext);
    return ApiResponse.ok(userMapper.toRoleResponseList(roles));
  }

  /**
   * 역할 상세 조회
   *
   * @param id 역할 ID
   * @param context 요청 컨텍스트
   * @return 역할 상세 정보
   */
  @ApiDocs(RoleDocs.GetRole.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<RoleResponse>> getRole(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    var role = roleService.getRole(id, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(role));
  }

  /**
   * 역할 생성
   *
   * @param request 역할 생성 요청
   * @param context 요청 컨텍스트
   * @return 생성된 역할 정보
   */
  @ApiDocs(RoleDocs.CreateRole.class)
  @PostMapping
  public ResponseEntity<ApiBody<RoleResponse>> createRole(
      @RequestBody @Valid CreateRoleRequest request, @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var role = roleService.createRole(command, serviceContext);
    return ApiResponse.created(userMapper.toResponse(role));
  }

  /**
   * 역할 수정 (부분 수정)
   *
   * @param id 역할 ID
   * @param request 역할 수정 요청
   * @param context 요청 컨텍스트
   * @return 수정된 역할 정보
   */
  @ApiDocs(RoleDocs.UpdateRole.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<RoleResponse>> updateRole(
      @PathVariable Long id,
      @RequestBody @Valid UpdateRoleRequest request,
      @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var role = roleService.updateRole(id, command, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(role));
  }

  /**
   * 역할 삭제
   *
   * @param id 역할 ID
   * @param context 요청 컨텍스트
   * @return 성공 응답
   */
  @ApiDocs(RoleDocs.DeleteRole.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteRole(@PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    roleService.deleteRole(id, serviceContext);
    return ApiResponse.noContent();
  }

  /**
   * 역할별 권한 조회
   *
   * @param id 역할 ID
   * @param context 요청 컨텍스트
   * @return 계층적 권한 구조
   */
  @ApiDocs(RoleDocs.GetRolePermissions.class)
  @GetMapping("/{id}/permissions")
  public ResponseEntity<ApiBody<Map<String, List<String>>>> getRolePermissions(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    return ApiResponse.ok(roleService.getRolePermissions(id, serviceContext));
  }

  /**
   * 역할별 권한 전체 교체
   *
   * @param id 역할 ID
   * @param request 권한 교체 요청
   * @param context 요청 컨텍스트
   * @return 업데이트된 역할 정보
   */
  @ApiDocs(RoleDocs.UpdateRolePermissions.class)
  @PutMapping("/{id}/permissions")
  public ResponseEntity<ApiBody<RoleResponse>> updateRolePermissions(
      @PathVariable Long id,
      @RequestBody @Valid UpdateRolePermissionsRequest request,
      @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var role = roleService.updateRolePermissions(id, command, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(role));
  }
}
