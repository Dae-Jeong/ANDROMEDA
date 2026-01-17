package me.daejeong.andromeda.api.service.user.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.user.AssignWarehousesRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangePasswordRequest;
import me.daejeong.andromeda.api.dto.request.user.ChangeRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.CreateUserRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateUserRequest;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.response.user.AuditLogResponse;
import me.daejeong.andromeda.api.dto.response.user.DepartmentResponse;
import me.daejeong.andromeda.api.dto.response.user.RoleResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.dto.search.UserSearchCriteria;
import me.daejeong.andromeda.api.service.user.UserService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockUserService implements UserService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, UserResponse> users = new ConcurrentHashMap<>();

  public MockUserService() {
    initMockData();
  }

  private void initMockData() {
    DepartmentResponse adminDept =
        DepartmentResponse.builder().id(1L).code("ADMIN").name("관리부").active(true).build();
    DepartmentResponse salesDept =
        DepartmentResponse.builder().id(2L).code("SALES").name("영업부").active(true).build();
    DepartmentResponse logisticsDept =
        DepartmentResponse.builder().id(3L).code("LOGISTICS").name("물류부").active(true).build();

    RoleResponse adminRole =
        RoleResponse.builder()
            .id(1L)
            .code("ADMIN")
            .name("관리자")
            .permissions(Map.of("*", List.of("*")))
            .active(true)
            .build();
    RoleResponse managerRole =
        RoleResponse.builder()
            .id(2L)
            .code("MANAGER")
            .name("매니저")
            .permissions(
                Map.of("user", List.of("READ"), "product", List.of("*"), "inventory", List.of("*")))
            .active(true)
            .build();
    RoleResponse staffRole =
        RoleResponse.builder()
            .id(3L)
            .code("STAFF")
            .name("직원")
            .permissions(Map.of("product", List.of("READ"), "inventory", List.of("READ", "UPDATE")))
            .active(true)
            .build();

    WarehouseResponse mainWarehouse =
        WarehouseResponse.builder()
            .id(1L)
            .code("WH001")
            .name("본사 창고")
            .address("서울시 강남구")
            .active(true)
            .build();
    WarehouseResponse subWarehouse =
        WarehouseResponse.builder()
            .id(2L)
            .code("WH002")
            .name("부산 창고")
            .address("부산시 해운대구")
            .active(true)
            .build();

    users.put(
        1L,
        UserResponse.builder()
            .id(1L)
            .loginId("admin")
            .name("관리자")
            .email("admin@andromeda.com")
            .phone("010-1234-5678")
            .department(adminDept)
            .role(adminRole)
            .warehouses(List.of(mainWarehouse, subWarehouse))
            .active(true)
            .lastLoginAt(LocalDateTime.now().minusDays(1))
            .createdAt(LocalDateTime.now().minusMonths(6))
            .createdBy(1L)
            .build());
    users.put(
        2L,
        UserResponse.builder()
            .id(2L)
            .loginId("manager")
            .name("매니저")
            .email("manager@andromeda.com")
            .phone("010-2345-6789")
            .department(salesDept)
            .role(managerRole)
            .warehouses(List.of(mainWarehouse))
            .active(true)
            .lastLoginAt(LocalDateTime.now().minusHours(2))
            .createdAt(LocalDateTime.now().minusMonths(3))
            .createdBy(1L)
            .build());
    users.put(
        3L,
        UserResponse.builder()
            .id(3L)
            .loginId("staff")
            .name("직원")
            .email("staff@andromeda.com")
            .phone("010-3456-7890")
            .department(logisticsDept)
            .role(staffRole)
            .warehouses(List.of(mainWarehouse, subWarehouse))
            .active(true)
            .lastLoginAt(LocalDateTime.now().minusMinutes(30))
            .createdAt(LocalDateTime.now().minusMonths(1))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<UserResponse> getUsers(
      UserSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(users.values());
  }

  @Override
  public UserResponse getUser(Long id, RequestContext context) {
    return users.get(id);
  }

  @Override
  public UserResponse createUser(CreateUserRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    DepartmentResponse dept =
        request.departmentId() != null
            ? DepartmentResponse.builder()
                .id(request.departmentId())
                .code("DEPT")
                .name("부서")
                .active(true)
                .build()
            : null;
    RoleResponse role =
        RoleResponse.builder()
            .id(request.roleId())
            .code("ROLE")
            .name("역할")
            .permissions(Map.of())
            .active(true)
            .build();

    UserResponse user =
        UserResponse.builder()
            .id(id)
            .loginId(request.loginId())
            .name(request.name())
            .email(request.email())
            .phone(request.phone())
            .department(dept)
            .role(role)
            .warehouses(List.of())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    users.put(id, user);
    return user;
  }

  @Override
  public UserResponse updateUser(Long id, UpdateUserRequest request, RequestContext context) {
    UserResponse existing = users.get(id);
    if (existing == null) return null;

    DepartmentResponse dept =
        request.departmentId() != null
            ? DepartmentResponse.builder()
                .id(request.departmentId())
                .code("DEPT")
                .name("부서")
                .active(true)
                .build()
            : existing.department();

    UserResponse updated =
        UserResponse.builder()
            .id(id)
            .loginId(existing.loginId())
            .name(request.name() != null ? request.name() : existing.name())
            .email(request.email() != null ? request.email() : existing.email())
            .phone(request.phone() != null ? request.phone() : existing.phone())
            .department(dept)
            .role(existing.role())
            .warehouses(existing.warehouses())
            .active(request.active() != null ? request.active() : existing.active())
            .lastLoginAt(existing.lastLoginAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    users.put(id, updated);
    return updated;
  }

  @Override
  public void deleteUser(Long id, RequestContext context) {
    users.remove(id);
  }

  @Override
  public void changePassword(Long id, ChangePasswordRequest request, RequestContext context) {
    // Mock: 비밀번호 변경 성공
  }

  @Override
  public UserResponse changeRole(Long id, ChangeRoleRequest request, RequestContext context) {
    UserResponse existing = users.get(id);
    if (existing == null) return null;

    RoleResponse newRole =
        RoleResponse.builder()
            .id(request.roleId())
            .code("ROLE")
            .name("변경된역할")
            .permissions(Map.of())
            .active(true)
            .build();

    UserResponse updated =
        UserResponse.builder()
            .id(id)
            .loginId(existing.loginId())
            .name(existing.name())
            .email(existing.email())
            .phone(existing.phone())
            .department(existing.department())
            .role(newRole)
            .warehouses(existing.warehouses())
            .active(existing.active())
            .lastLoginAt(existing.lastLoginAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    users.put(id, updated);
    return updated;
  }

  @Override
  public List<AuditLogResponse> getAuditLogs(
      Long id, CursorPageRequest page, RequestContext context) {
    return List.of(
        AuditLogResponse.builder()
            .id(1L)
            .userId(id)
            .userLoginId("admin")
            .action("UPDATE")
            .entityType("USER")
            .entityId(id)
            .beforeValue("{\"name\":\"이전이름\"}")
            .afterValue("{\"name\":\"새이름\"}")
            .description("이름 변경")
            .ipAddress("192.168.1.1")
            .userAgent("Mozilla/5.0")
            .createdAt(LocalDateTime.now())
            .build(),
        AuditLogResponse.builder()
            .id(2L)
            .userId(id)
            .userLoginId("admin")
            .action("UPDATE")
            .entityType("USER")
            .entityId(id)
            .beforeValue("{\"email\":\"old@email.com\"}")
            .afterValue("{\"email\":\"new@email.com\"}")
            .description("이메일 변경")
            .ipAddress("192.168.1.1")
            .userAgent("Mozilla/5.0")
            .createdAt(LocalDateTime.now().minusHours(1))
            .build());
  }

  @Override
  public UserResponse assignWarehouses(
      Long id, AssignWarehousesRequest request, RequestContext context) {
    UserResponse existing = users.get(id);
    if (existing == null) return null;

    List<WarehouseResponse> warehouses =
        request.warehouseIds().stream()
            .map(
                whId ->
                    WarehouseResponse.builder()
                        .id(whId)
                        .code("WH" + String.format("%03d", whId))
                        .name("창고 " + whId)
                        .active(true)
                        .build())
            .toList();

    UserResponse updated =
        UserResponse.builder()
            .id(id)
            .loginId(existing.loginId())
            .name(existing.name())
            .email(existing.email())
            .phone(existing.phone())
            .department(existing.department())
            .role(existing.role())
            .warehouses(warehouses)
            .active(existing.active())
            .lastLoginAt(existing.lastLoginAt())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    users.put(id, updated);
    return updated;
  }
}
