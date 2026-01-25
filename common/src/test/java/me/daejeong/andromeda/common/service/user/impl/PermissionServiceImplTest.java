package me.daejeong.andromeda.common.service.user.impl;

import static me.daejeong.andromeda.common.fixture.PermissionFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.List;
import me.daejeong.andromeda.common.repository.user.PermissionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@DisplayName("PermissionServiceImpl")
@ExtendWith(MockitoExtension.class)
class PermissionServiceImplTest {

  @InjectMocks private PermissionServiceImpl permissionService;

  @Mock private PermissionRepository permissionRepository;

  // ==================== getPermissions ====================

  @Nested
  @DisplayName("getPermissions 메서드는")
  class GetPermissions {

    @Nested
    @DisplayName("조회하면")
    class WhenCalled {

      /**
       * 권한 전체 조회 - 정상 케이스
       *
       * <p>시나리오: 등록된 모든 권한을 조회하면 전체 권한 목록이 반환된다.
       *
       * <p>관점: 권한 전체 조회 기본 동작 검증
       *
       * <p>Given: 여러 권한이 존재함 When: getPermissions() 호출 Then: 모든 권한 목록 반환
       */
      @Test
      @DisplayName("모든 권한 목록을 반환한다")
      void returnsAllPermissions() {
        // given
        var permissions = List.of(permission(), userCreatePermission(), productReadPermission());
        given(permissionRepository.findAll()).willReturn(permissions);

        // when
        var result = permissionService.getPermissions(adminContext());

        // then
        assertThat(result).hasSize(3);
        assertThat(result.get(0).code()).isEqualTo("USER_READ");
        assertThat(result.get(1).code()).isEqualTo("USER_CREATE");
        assertThat(result.get(2).code()).isEqualTo("PRODUCT_READ");
      }
    }

    @Nested
    @DisplayName("권한이 없으면")
    class WithNoPermissions {

      /**
       * 권한 전체 조회 - 경계 케이스 (빈 목록)
       *
       * <p>시나리오: 등록된 권한이 없으면 빈 목록이 반환된다.
       *
       * <p>관점: 데이터가 없는 경우의 경계 조건 검증
       *
       * <p>Given: 등록된 권한이 없음 When: getPermissions() 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(permissionRepository.findAll()).willReturn(List.of());

        // when
        var result = permissionService.getPermissions(adminContext());

        // then
        assertThat(result).isEmpty();
      }
    }
  }

  // ==================== getPermissionsByDomain ====================

  @Nested
  @DisplayName("getPermissionsByDomain 메서드는")
  class GetPermissionsByDomain {

    @Nested
    @DisplayName("존재하는 카테고리로 조회하면")
    class WithExistingCategory {

      /**
       * 카테고리별 권한 조회 - 정상 케이스
       *
       * <p>시나리오: 특정 카테고리로 권한 조회 시 해당 카테고리의 권한 목록이 반환된다.
       *
       * <p>관점: 카테고리 필터링 기반 권한 조회 기본 동작 검증
       *
       * <p>Given: USER 카테고리에 여러 권한이 존재함 When: getPermissionsByDomain("USER") 호출 Then: 해당 카테고리의 권한
       * 목록 반환
       */
      @Test
      @DisplayName("해당 카테고리의 권한 목록을 반환한다")
      void returnsPermissionsByCategory() {
        // given
        var permissions = List.of(permission(), userCreatePermission(), userUpdatePermission());
        given(permissionRepository.findByCategory("USER")).willReturn(permissions);

        // when
        var result = permissionService.getPermissionsByDomain("USER", adminContext());

        // then
        assertThat(result).hasSize(3);
        assertThat(result).allMatch(p -> p.category().equals("USER"));
      }
    }

    @Nested
    @DisplayName("존재하지 않는 카테고리로 조회하면")
    class WithNonExistingCategory {

      /**
       * 카테고리별 권한 조회 - 경계 케이스 (빈 목록)
       *
       * <p>시나리오: 존재하지 않는 카테고리로 조회하면 빈 목록이 반환된다.
       *
       * <p>관점: 존재하지 않는 카테고리 조회 시 예외 대신 빈 목록 반환 검증
       *
       * <p>Given: UNKNOWN 카테고리에 권한이 없음 When: getPermissionsByDomain("UNKNOWN") 호출 Then: 빈 목록 반환
       */
      @Test
      @DisplayName("빈 목록을 반환한다")
      void returnsEmptyList() {
        // given
        given(permissionRepository.findByCategory("UNKNOWN")).willReturn(List.of());

        // when
        var result = permissionService.getPermissionsByDomain("UNKNOWN", adminContext());

        // then
        assertThat(result).isEmpty();
      }
    }
  }
}
