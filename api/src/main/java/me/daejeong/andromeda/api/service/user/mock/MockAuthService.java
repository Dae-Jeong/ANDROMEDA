package me.daejeong.andromeda.api.service.user.mock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.daejeong.andromeda.api.dto.request.user.LoginRequest;
import me.daejeong.andromeda.api.dto.request.user.RefreshTokenRequest;
import me.daejeong.andromeda.api.dto.response.inventory.WarehouseResponse;
import me.daejeong.andromeda.api.dto.response.user.DepartmentResponse;
import me.daejeong.andromeda.api.dto.response.user.LoginResponse;
import me.daejeong.andromeda.api.dto.response.user.RoleResponse;
import me.daejeong.andromeda.api.dto.response.user.TokenResponse;
import me.daejeong.andromeda.api.dto.response.user.UserResponse;
import me.daejeong.andromeda.api.service.user.AuthService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockAuthService implements AuthService {

  private final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();
  private final Map<Long, UserResponse> users = new ConcurrentHashMap<>();

  public MockAuthService() {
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
  public LoginResponse login(LoginRequest request) {
    // Mock: loginId가 존재하면 로그인 성공
    UserResponse user =
        users.values().stream()
            .filter(u -> u.loginId().equals(request.loginId()))
            .findFirst()
            .orElse(users.get(1L));

    String accessToken = "mock-access-" + UUID.randomUUID();
    String refreshToken = "mock-refresh-" + UUID.randomUUID();
    tokenToUserId.put(accessToken, user.id());
    tokenToUserId.put(refreshToken, user.id());

    return LoginResponse.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .tokenType("Bearer")
        .expiresIn(3600L)
        .user(user)
        .build();
  }

  @Override
  public void logout(RequestContext context) {
    // Mock: 토큰 무효화 (실제로는 아무것도 안함)
  }

  @Override
  public TokenResponse refresh(RefreshTokenRequest request) {
    String newAccessToken = "mock-access-" + UUID.randomUUID();
    return TokenResponse.builder()
        .accessToken(newAccessToken)
        .refreshToken(request.refreshToken())
        .tokenType("Bearer")
        .expiresIn(3600L)
        .build();
  }

  @Override
  public UserResponse getCurrentUser(RequestContext context) {
    return users.getOrDefault(context.userId(), users.get(1L));
  }
}
