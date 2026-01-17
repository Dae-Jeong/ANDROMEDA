package me.daejeong.andromeda.api.service.user.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import me.daejeong.andromeda.api.dto.request.user.CreateDepartmentRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateDepartmentRequest;
import me.daejeong.andromeda.api.dto.response.user.DepartmentResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.DepartmentSearchCriteria;
import me.daejeong.andromeda.api.service.user.DepartmentService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockDepartmentService implements DepartmentService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, DepartmentResponse> departments = new ConcurrentHashMap<>();

  public MockDepartmentService() {
    initMockData();
  }

  private void initMockData() {
    departments.put(
        1L,
        DepartmentResponse.builder()
            .id(1L)
            .code("ADM")
            .name("관리부")
            .description("관리 부서")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(100))
            .createdBy(1L)
            .build());
    departments.put(
        2L,
        DepartmentResponse.builder()
            .id(2L)
            .code("SLS")
            .name("영업부")
            .description("영업 부서")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(90))
            .createdBy(1L)
            .build());
    departments.put(
        3L,
        DepartmentResponse.builder()
            .id(3L)
            .code("LOG")
            .name("물류부")
            .description("물류 부서")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(80))
            .createdBy(1L)
            .build());
    departments.put(
        4L,
        DepartmentResponse.builder()
            .id(4L)
            .code("SLS1")
            .name("영업1팀")
            .parentDepartmentId(2L)
            .parentDepartmentName("영업부")
            .description("영업1팀")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(70))
            .createdBy(1L)
            .build());
    departments.put(
        5L,
        DepartmentResponse.builder()
            .id(5L)
            .code("SLS2")
            .name("영업2팀")
            .parentDepartmentId(2L)
            .parentDepartmentName("영업부")
            .description("영업2팀")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(60))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<DepartmentResponse> getDepartments(
      DepartmentSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(departments.values());
  }

  @Override
  public DepartmentResponse getDepartment(Long id, RequestContext context) {
    return departments.get(id);
  }

  @Override
  public DepartmentResponse createDepartment(
      CreateDepartmentRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    DepartmentResponse parent =
        request.parentDepartmentId() != null ? departments.get(request.parentDepartmentId()) : null;
    DepartmentResponse dept =
        DepartmentResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .parentDepartmentId(request.parentDepartmentId())
            .parentDepartmentName(parent != null ? parent.name() : null)
            .description(request.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    departments.put(id, dept);
    return dept;
  }

  @Override
  public DepartmentResponse updateDepartment(
      Long id, UpdateDepartmentRequest request, RequestContext context) {
    DepartmentResponse existing = departments.get(id);
    if (existing == null) return null;

    DepartmentResponse parent =
        request.parentDepartmentId() != null
            ? departments.get(request.parentDepartmentId())
            : (existing.parentDepartmentId() != null
                ? departments.get(existing.parentDepartmentId())
                : null);

    DepartmentResponse updated =
        DepartmentResponse.builder()
            .id(id)
            .code(existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .parentDepartmentId(
                request.parentDepartmentId() != null
                    ? request.parentDepartmentId()
                    : existing.parentDepartmentId())
            .parentDepartmentName(parent != null ? parent.name() : null)
            .description(
                request.description() != null ? request.description() : existing.description())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    departments.put(id, updated);
    return updated;
  }

  @Override
  public void deleteDepartment(Long id, RequestContext context) {
    departments.remove(id);
  }

  @Override
  public List<DepartmentResponse> getChildDepartments(Long id, RequestContext context) {
    return departments.values().stream()
        .filter(d -> id.equals(d.parentDepartmentId()))
        .collect(Collectors.toList());
  }

  @Override
  public List<UserResponse> getDepartmentUsers(
      Long id, CursorPageRequest page, RequestContext context) {
    // Mock: 빈 리스트 반환 (실제로는 User와 연계 필요)
    return List.of();
  }

  @Override
  public List<DepartmentResponse> getDepartmentTree(RequestContext context) {
    // 최상위 부서만 조회 후 children 구성
    List<DepartmentResponse> roots =
        departments.values().stream()
            .filter(d -> d.parentDepartmentId() == null)
            .map(this::buildTreeNode)
            .collect(Collectors.toList());
    return roots;
  }

  private DepartmentResponse buildTreeNode(DepartmentResponse dept) {
    List<DepartmentResponse> children =
        departments.values().stream()
            .filter(d -> dept.id().equals(d.parentDepartmentId()))
            .map(this::buildTreeNode)
            .collect(Collectors.toList());

    return DepartmentResponse.builder()
        .id(dept.id())
        .code(dept.code())
        .name(dept.name())
        .parentDepartmentId(dept.parentDepartmentId())
        .parentDepartmentName(dept.parentDepartmentName())
        .description(dept.description())
        .active(dept.active())
        .children(children.isEmpty() ? null : children)
        .createdAt(dept.createdAt())
        .createdBy(dept.createdBy())
        .updatedAt(dept.updatedAt())
        .updatedBy(dept.updatedBy())
        .build();
  }
}
