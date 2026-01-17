package me.daejeong.andromeda.api.controller.user;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.user.DepartmentDocs;
import me.daejeong.andromeda.api.dto.request.user.CreateDepartmentRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateDepartmentRequest;
import me.daejeong.andromeda.api.dto.response.user.DepartmentResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.DepartmentSearchCriteria;
import me.daejeong.andromeda.api.mapper.user.UserMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.user.DepartmentService;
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

/**
 * 부서 관리 API
 *
 * <p>부서 CRUD, 계층 구조 조회, 부서별 사용자 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
@Tag(name = "부서", description = "부서 CRUD, 계층 구조 조회, 부서별 사용자 조회")
public class DepartmentController {

  private final DepartmentService departmentService;
  private final UserMapper userMapper;

  /**
   * 부서 목록 조회 (계층 구조)
   *
   * @param criteria 검색 조건 (code, name, parentId, rootOnly, active)
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 부서 목록
   */
  @ApiDocs(DepartmentDocs.GetDepartments.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<DepartmentResponse>>> getDepartments(
      @ModelAttribute DepartmentSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = userMapper.toCondition(criteria);
    var pageRequest = userMapper.toPageRequest(page);
    var serviceContext = userMapper.toServiceContext(context);
    var departments = departmentService.getDepartments(condition, pageRequest, serviceContext);
    return ApiResponse.ok(userMapper.toDepartmentResponseList(departments));
  }

  /**
   * 부서 상세 조회
   *
   * @param id 부서 ID
   * @param context 요청 컨텍스트
   * @return 부서 상세 정보
   */
  @ApiDocs(DepartmentDocs.GetDepartment.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<DepartmentResponse>> getDepartment(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    var department = departmentService.getDepartment(id, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(department));
  }

  /**
   * 부서 생성
   *
   * @param request 부서 생성 요청
   * @param context 요청 컨텍스트
   * @return 생성된 부서 정보
   */
  @ApiDocs(DepartmentDocs.CreateDepartment.class)
  @PostMapping
  public ResponseEntity<ApiBody<DepartmentResponse>> createDepartment(
      @RequestBody @Valid CreateDepartmentRequest request, @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var department = departmentService.createDepartment(command, serviceContext);
    return ApiResponse.created(userMapper.toResponse(department));
  }

  /**
   * 부서 수정 (부분 수정)
   *
   * @param id 부서 ID
   * @param request 부서 수정 요청
   * @param context 요청 컨텍스트
   * @return 수정된 부서 정보
   */
  @ApiDocs(DepartmentDocs.UpdateDepartment.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<DepartmentResponse>> updateDepartment(
      @PathVariable Long id,
      @RequestBody @Valid UpdateDepartmentRequest request,
      @Context RequestContext context) {
    var command = userMapper.toCommand(request);
    var serviceContext = userMapper.toServiceContext(context);
    var department = departmentService.updateDepartment(id, command, serviceContext);
    return ApiResponse.ok(userMapper.toResponse(department));
  }

  /**
   * 부서 삭제
   *
   * @param id 부서 ID
   * @param context 요청 컨텍스트
   * @return 성공 응답
   */
  @ApiDocs(DepartmentDocs.DeleteDepartment.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteDepartment(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    departmentService.deleteDepartment(id, serviceContext);
    return ApiResponse.noContent();
  }

  /**
   * 하위 부서 조회
   *
   * @param id 상위 부서 ID
   * @param context 요청 컨텍스트
   * @return 하위 부서 목록
   */
  @ApiDocs(DepartmentDocs.GetChildDepartments.class)
  @GetMapping("/{id}/children")
  public ResponseEntity<ApiBody<List<DepartmentResponse>>> getChildDepartments(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = userMapper.toServiceContext(context);
    var children = departmentService.getChildDepartments(id, serviceContext);
    return ApiResponse.ok(userMapper.toDepartmentResponseList(children));
  }

  /**
   * 부서 소속 사용자 조회
   *
   * @param id 부서 ID
   * @param page 페이지네이션
   * @param context 요청 컨텍스트
   * @return 부서 소속 사용자 목록
   */
  @ApiDocs(DepartmentDocs.GetDepartmentUsers.class)
  @GetMapping("/{id}/users")
  public ResponseEntity<ApiBody<List<UserResponse>>> getDepartmentUsers(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = userMapper.toPageRequest(page);
    var serviceContext = userMapper.toServiceContext(context);
    var users = departmentService.getDepartmentUsers(id, pageRequest, serviceContext);
    return ApiResponse.ok(userMapper.toUserResponseList(users));
  }
}
