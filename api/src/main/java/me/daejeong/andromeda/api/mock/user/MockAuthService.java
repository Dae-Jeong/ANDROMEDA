package me.daejeong.andromeda.api.mock.user;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import me.daejeong.andromeda.common.dto.user.DepartmentInfo;
import me.daejeong.andromeda.common.dto.user.LoginCommand;
import me.daejeong.andromeda.common.dto.user.LoginInfo;
import me.daejeong.andromeda.common.dto.user.RefreshTokenCommand;
import me.daejeong.andromeda.common.dto.user.RoleInfo;
import me.daejeong.andromeda.common.dto.user.TokenInfo;
import me.daejeong.andromeda.common.dto.user.UserInfo;
import me.daejeong.andromeda.common.dto.user.WarehouseInfo;
import me.daejeong.andromeda.common.service.user.AuthService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockAuthService implements AuthService {

  private final Map<String, Long> tokenToUserId = new ConcurrentHashMap<>();
  private final Map<Long, UserInfo> users = new ConcurrentHashMap<>();

  public MockAuthService() {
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
  public LoginInfo login(LoginCommand command) {
    // Mock: loginId가 존재하면 로그인 성공
    UserInfo user =
        users.values().stream()
            .filter(u -> u.loginId().equals(command.loginId()))
            .findFirst()
            .orElse(users.get(1L));

    String accessToken = "mock-access-" + UUID.randomUUID();
    String refreshToken = "mock-refresh-" + UUID.randomUUID();
    tokenToUserId.put(accessToken, user.id());
    tokenToUserId.put(refreshToken, user.id());

    return LoginInfo.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .tokenType("Bearer")
        .expiresIn(3600L)
        .user(user)
        .build();
  }

  @Override
  public void logout(ServiceContext context) {
    // Mock: 토큰 무효화 (실제로는 아무것도 안함)
  }

  @Override
  public TokenInfo refresh(RefreshTokenCommand command) {
    String newAccessToken = "mock-access-" + UUID.randomUUID();
    return TokenInfo.builder()
        .accessToken(newAccessToken)
        .refreshToken(command.refreshToken())
        .tokenType("Bearer")
        .expiresIn(3600L)
        .build();
  }

  @Override
  public UserInfo getCurrentUser(ServiceContext context) {
    return users.getOrDefault(context.userId(), users.get(1L));
  }
}
