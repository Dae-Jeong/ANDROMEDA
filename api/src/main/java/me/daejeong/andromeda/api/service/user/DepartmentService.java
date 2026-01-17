package me.daejeong.andromeda.api.service.user;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.user.CreateDepartmentRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateDepartmentRequest;
import me.daejeong.andromeda.api.dto.response.user.DepartmentResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.DepartmentSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 부서 서비스 */
public interface DepartmentService {

  /** 부서 목록 조회 */
  List<DepartmentResponse> getDepartments(
      DepartmentSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 부서 상세 조회 */
  DepartmentResponse getDepartment(Long id, RequestContext context);

  /** 부서 생성 */
  DepartmentResponse createDepartment(CreateDepartmentRequest request, RequestContext context);

  /** 부서 수정 */
  DepartmentResponse updateDepartment(
      Long id, UpdateDepartmentRequest request, RequestContext context);

  /** 부서 삭제 */
  void deleteDepartment(Long id, RequestContext context);

  /** 하위 부서 조회 */
  List<DepartmentResponse> getChildDepartments(Long id, RequestContext context);

  /** 부서 소속 사용자 조회 */
  List<UserResponse> getDepartmentUsers(Long id, CursorPageRequest page, RequestContext context);

  /** 부서 전체 계층 트리 조회 */
  List<DepartmentResponse> getDepartmentTree(RequestContext context);
}
