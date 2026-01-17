package me.daejeong.andromeda.api.mock.user;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import me.daejeong.andromeda.common.dto.user.CreateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.DepartmentSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateDepartmentCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.service.user.DepartmentService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockDepartmentService implements DepartmentService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, DepartmentInfo> departments = new ConcurrentHashMap<>();

  public MockDepartmentService() {
    initMockData();
  }

  private void initMockData() {
    departments.put(
        1L,
        DepartmentInfo.builder()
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
        DepartmentInfo.builder()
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
        DepartmentInfo.builder()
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
        DepartmentInfo.builder()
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
        DepartmentInfo.builder()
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
  public List<DepartmentInfo> getDepartments(
      DepartmentSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(departments.values());
  }

  @Override
  public DepartmentInfo getDepartment(Long id, ServiceContext context) {
    return departments.get(id);
  }

  @Override
  public DepartmentInfo createDepartment(CreateDepartmentCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    DepartmentInfo parent =
        command.parentDepartmentId() != null ? departments.get(command.parentDepartmentId()) : null;
    DepartmentInfo dept =
        DepartmentInfo.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .parentDepartmentId(command.parentDepartmentId())
            .parentDepartmentName(parent != null ? parent.name() : null)
            .description(command.description())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    departments.put(id, dept);
    return dept;
  }

  @Override
  public DepartmentInfo updateDepartment(
      Long id, UpdateDepartmentCommand command, ServiceContext context) {
    DepartmentInfo existing = departments.get(id);
    if (existing == null) return null;

    DepartmentInfo parent =
        command.parentDepartmentId() != null
            ? departments.get(command.parentDepartmentId())
            : (existing.parentDepartmentId() != null
                ? departments.get(existing.parentDepartmentId())
                : null);

    DepartmentInfo updated =
        DepartmentInfo.builder()
            .id(id)
            .code(existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .parentDepartmentId(
                command.parentDepartmentId() != null
                    ? command.parentDepartmentId()
                    : existing.parentDepartmentId())
            .parentDepartmentName(parent != null ? parent.name() : null)
            .description(
                command.description() != null ? command.description() : existing.description())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    departments.put(id, updated);
    return updated;
  }

  @Override
  public void deleteDepartment(Long id, ServiceContext context) {
    departments.remove(id);
  }

  @Override
  public List<DepartmentInfo> getChildDepartments(Long id, ServiceContext context) {
    return departments.values().stream()
        .filter(d -> id.equals(d.parentDepartmentId()))
        .collect(Collectors.toList());
  }

  @Override
  public List<UserInfo> getDepartmentUsers(Long id, PageRequest page, ServiceContext context) {
    // Mock: 빈 리스트 반환 (실제로는 User와 연계 필요)
    return List.of();
  }

  @Override
  public List<DepartmentInfo> getDepartmentTree(ServiceContext context) {
    // 최상위 부서만 조회 후 children 구성
    List<DepartmentInfo> roots =
        departments.values().stream()
            .filter(d -> d.parentDepartmentId() == null)
            .map(this::buildTreeNode)
            .collect(Collectors.toList());
    return roots;
  }

  private DepartmentInfo buildTreeNode(DepartmentInfo dept) {
    List<DepartmentInfo> children =
        departments.values().stream()
            .filter(d -> dept.id().equals(d.parentDepartmentId()))
            .map(this::buildTreeNode)
            .collect(Collectors.toList());

    return DepartmentInfo.builder()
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
