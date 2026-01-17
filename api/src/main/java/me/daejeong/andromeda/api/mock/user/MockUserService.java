package me.daejeong.andromeda.api.mock.user;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.user.AssignWarehousesCommand;
import me.daejeong.andromeda.common.dto.user.AuditLogInfo;
import me.daejeong.andromeda.common.dto.user.ChangePasswordCommand;
import me.daejeong.andromeda.common.dto.user.ChangeRoleCommand;
import me.daejeong.andromeda.common.dto.user.CreateUserCommand;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.UpdateUserCommand;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.dto.user.UserSearchCondition;
import me.daejeong.andromeda.common.dto.user.WarehouseInfo;
import me.daejeong.andromeda.common.service.user.UserService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockUserService implements UserService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, UserInfo> users = new ConcurrentHashMap<>();

  public MockUserService() {
    initMockData();
  }

  private void initMockData() {
    DepartmentInfo adminDept =
        DepartmentInfo.builder().id(1L).code("ADMIN").name("관리부").active(true).build();
    DepartmentInfo salesDept =
        DepartmentInfo.builder().id(2L).code("SALES").name("영업부").active(true).build();
    DepartmentInfo logisticsDept =
        DepartmentInfo.builder().id(3L).code("LOGISTICS").name("물류부").active(true).build();

    RoleInfo adminRole =
        RoleInfo.builder()
            .id(1L)
            .code("ADMIN")
            .name("관리자")
            .permissions(Map.of("*", List.of("*")))
            .active(true)
            .build();
    RoleInfo managerRole =
        RoleInfo.builder()
            .id(2L)
            .code("MANAGER")
            .name("매니저")
            .permissions(
                Map.of("user", List.of("READ"), "product", List.of("*"), "inventory", List.of("*")))
            .active(true)
            .build();
    RoleInfo staffRole =
        RoleInfo.builder()
            .id(3L)
            .code("STAFF")
            .name("직원")
            .permissions(Map.of("product", List.of("READ"), "inventory", List.of("READ", "UPDATE")))
            .active(true)
            .build();

    WarehouseInfo mainWarehouse =
        WarehouseInfo.builder()
            .id(1L)
            .code("WH001")
            .name("본사 창고")
            .address("서울시 강남구")
            .active(true)
            .build();
    WarehouseInfo subWarehouse =
        WarehouseInfo.builder()
            .id(2L)
            .code("WH002")
            .name("부산 창고")
            .address("부산시 해운대구")
            .active(true)
            .build();

    users.put(
        1L,
        UserInfo.builder()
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
        UserInfo.builder()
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
        UserInfo.builder()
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
  public List<UserInfo> getUsers(
      UserSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(users.values());
  }

  @Override
  public UserInfo getUser(Long id, ServiceContext context) {
    return users.get(id);
  }

  @Override
  public UserInfo createUser(CreateUserCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    DepartmentInfo dept =
        command.departmentId() != null
            ? DepartmentInfo.builder()
                .id(command.departmentId())
                .code("DEPT")
                .name("부서")
                .active(true)
                .build()
            : null;
    RoleInfo role =
        RoleInfo.builder()
            .id(command.roleId())
            .code("ROLE")
            .name("역할")
            .permissions(Map.of())
            .active(true)
            .build();

    UserInfo user =
        UserInfo.builder()
            .id(id)
            .loginId(command.loginId())
            .name(command.name())
            .email(command.email())
            .phone(command.phone())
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
  public UserInfo updateUser(Long id, UpdateUserCommand command, ServiceContext context) {
    UserInfo existing = users.get(id);
    if (existing == null) return null;

    DepartmentInfo dept =
        command.departmentId() != null
            ? DepartmentInfo.builder()
                .id(command.departmentId())
                .code("DEPT")
                .name("부서")
                .active(true)
                .build()
            : existing.department();

    UserInfo updated =
        UserInfo.builder()
            .id(id)
            .loginId(existing.loginId())
            .name(command.name() != null ? command.name() : existing.name())
            .email(command.email() != null ? command.email() : existing.email())
            .phone(command.phone() != null ? command.phone() : existing.phone())
            .department(dept)
            .role(existing.role())
            .warehouses(existing.warehouses())
            .active(command.active() != null ? command.active() : existing.active())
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
  public void deleteUser(Long id, ServiceContext context) {
    users.remove(id);
  }

  @Override
  public void changePassword(Long id, ChangePasswordCommand command, ServiceContext context) {
    // Mock: 비밀번호 변경 성공
  }

  @Override
  public UserInfo changeRole(Long id, ChangeRoleCommand command, ServiceContext context) {
    UserInfo existing = users.get(id);
    if (existing == null) return null;

    RoleInfo newRole =
        RoleInfo.builder()
            .id(command.roleId())
            .code("ROLE")
            .name("변경된역할")
            .permissions(Map.of())
            .active(true)
            .build();

    UserInfo updated =
        UserInfo.builder()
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
  public List<AuditLogInfo> getAuditLogs(Long id, PageRequest page, ServiceContext context) {
    return List.of(
        AuditLogInfo.builder()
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
        AuditLogInfo.builder()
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
  public UserInfo assignWarehouses(
      Long id, AssignWarehousesCommand command, ServiceContext context) {
    UserInfo existing = users.get(id);
    if (existing == null) return null;

    List<WarehouseInfo> warehouses =
        command.warehouseIds().stream()
            .map(
                whId ->
                    WarehouseInfo.builder()
                        .id(whId)
                        .code("WH" + String.format("%03d", whId))
                        .name("창고 " + whId)
                        .active(true)
                        .build())
            .toList();

    UserInfo updated =
        UserInfo.builder()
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
