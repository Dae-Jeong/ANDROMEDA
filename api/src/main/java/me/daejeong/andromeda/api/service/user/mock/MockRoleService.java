package me.daejeong.andromeda.api.service.user.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.user.CreateRoleRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRolePermissionsRequest;
import me.daejeong.andromeda.api.dto.request.user.UpdateRoleRequest;
import me.daejeong.andromeda.api.dto.response.user.RoleResponse;
import me.daejeong.andromeda.api.dto.search.RoleSearchCriteria;
import me.daejeong.andromeda.api.service.user.RoleService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockRoleService implements RoleService {

  private final AtomicLong idGenerator = new AtomicLong(10);
  private final Map<Long, RoleResponse> roles = new ConcurrentHashMap<>();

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
        RoleResponse.builder()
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
        RoleResponse.builder()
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
        RoleResponse.builder()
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
  public List<RoleResponse> getRoles(
      RoleSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(roles.values());
  }

  @Override
  public RoleResponse getRole(Long id, RequestContext context) {
    return roles.get(id);
  }

  @Override
  public RoleResponse createRole(CreateRoleRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    RoleResponse role =
        RoleResponse.builder()
            .id(id)
            .code(request.code())
            .name(request.name())
            .description(request.description())
            .permissions(new HashMap<>())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    roles.put(id, role);
    return role;
  }

  @Override
  public RoleResponse updateRole(Long id, UpdateRoleRequest request, RequestContext context) {
    RoleResponse existing = roles.get(id);
    if (existing == null) return null;

    RoleResponse updated =
        RoleResponse.builder()
            .id(id)
            .code(existing.code())
            .name(request.name() != null ? request.name() : existing.name())
            .description(
                request.description() != null ? request.description() : existing.description())
            .permissions(existing.permissions())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    roles.put(id, updated);
    return updated;
  }

  @Override
  public void deleteRole(Long id, RequestContext context) {
    roles.remove(id);
  }

  @Override
  public Map<String, List<String>> getRolePermissions(Long id, RequestContext context) {
    RoleResponse role = roles.get(id);
    return role != null ? role.permissions() : new HashMap<>();
  }

  @Override
  public RoleResponse updateRolePermissions(
      Long id, UpdateRolePermissionsRequest request, RequestContext context) {
    RoleResponse existing = roles.get(id);
    if (existing == null) return null;

    // Convert List<String> to Map<String, List<String>> (category -> actions)
    Map<String, List<String>> permissionMap = new HashMap<>();
    for (String permission : request.permissions()) {
      permissionMap.put(permission, List.of("*"));
    }

    RoleResponse updated =
        RoleResponse.builder()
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
