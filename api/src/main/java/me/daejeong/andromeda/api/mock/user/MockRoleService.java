package me.daejeong.andromeda.api.mock.user;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.user.CreateRoleCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.RoleSearchCondition;
import me.daejeong.andromeda.common.dto.user.UpdateRoleCommand;
import me.daejeong.andromeda.common.dto.user.UpdateRolePermissionsCommand;
import me.daejeong.andromeda.common.service.user.RoleService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockRoleService implements RoleService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, RoleInfo> roles = new ConcurrentHashMap<>();

  public MockRoleService() {
    initMockData();
  }

  private void initMockData() {
    Map<String, List<String>> adminPerms = Map.of("*", List.of("*"));
    Map<String, List<String>> managerPerms =
        Map.of("user", List.of("READ"), "product", List.of("*"), "inventory", List.of("*"));
    Map<String, List<String>> staffPerms =
        Map.of("product", List.of("READ"), "inventory", List.of("READ", "UPDATE"));

    roles.put(
        1L,
        RoleInfo.builder()
            .id(1L)
            .code("ADMIN")
            .name("시스템 관리자")
            .description("전체 시스템 권한")
            .permissions(adminPerms)
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());
    roles.put(
        2L,
        RoleInfo.builder()
            .id(2L)
            .code("MANAGER")
            .name("매니저")
            .description("부서 관리 권한")
            .permissions(managerPerms)
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(20))
            .createdBy(1L)
            .build());
    roles.put(
        3L,
        RoleInfo.builder()
            .id(3L)
            .code("STAFF")
            .name("일반 직원")
            .description("기본 조회 권한")
            .permissions(staffPerms)
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(10))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<RoleInfo> getRoles(
      RoleSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(roles.values());
  }

  @Override
  public RoleInfo getRole(Long id, ServiceContext context) {
    return roles.get(id);
  }

  @Override
  public RoleInfo createRole(CreateRoleCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    RoleInfo role =
        RoleInfo.builder()
            .id(id)
            .code(command.code())
            .name(command.name())
            .description(command.description())
            .permissions(new HashMap<>())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    roles.put(id, role);
    return role;
  }

  @Override
  public RoleInfo updateRole(Long id, UpdateRoleCommand command, ServiceContext context) {
    RoleInfo existing = roles.get(id);
    if (existing == null) return null;

    RoleInfo updated =
        RoleInfo.builder()
            .id(id)
            .code(existing.code())
            .name(command.name() != null ? command.name() : existing.name())
            .description(
                command.description() != null ? command.description() : existing.description())
            .permissions(existing.permissions())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    roles.put(id, updated);
    return updated;
  }

  @Override
  public void deleteRole(Long id, ServiceContext context) {
    roles.remove(id);
  }

  @Override
  public Map<String, List<String>> getRolePermissions(Long id, ServiceContext context) {
    RoleInfo role = roles.get(id);
    return role != null ? role.permissions() : new HashMap<>();
  }

  @Override
  public RoleInfo updateRolePermissions(
      Long id, UpdateRolePermissionsCommand command, ServiceContext context) {
    RoleInfo existing = roles.get(id);
    if (existing == null) return null;

    // Convert List<String> to Map<String, List<String>> (category -> actions)
    Map<String, List<String>> permissionMap = new HashMap<>();
    for (String permission : command.permissions()) {
      permissionMap.put(permission, List.of("*"));
    }

    RoleInfo updated =
        RoleInfo.builder()
            .id(id)
            .code(existing.code())
            .name(existing.name())
            .description(existing.description())
            .permissions(permissionMap)
            .active(existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    roles.put(id, updated);
    return updated;
  }
}
