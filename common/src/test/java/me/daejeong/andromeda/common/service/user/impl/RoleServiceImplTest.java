package me.daejeong.andromeda.common.service.user.impl;

import static me.daejeong.andromeda.common.fixture.RoleFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.user.Role;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.user.RoleRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("RoleServiceImpl")
@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

  @InjectMocks private RoleServiceImpl roleService;

  @Mock private RoleRepository roleRepository;
  @Mock private UserRepository userRepository;

  // ==================== getRole ====================

  @Nested
  @DisplayName("getRole 메서드는")
  class GetRole {

    @Nested
    @DisplayName("존재하는 역할 ID로 조회하면")
    class WithExistingId {

      /**
       * 역할 단건 조회 - 정상 케이스
       *
       * <p>시나리오: 존재하는 역할 ID로 조회 시 역할 정보를 정상적으로 반환한다.
       *
       * <p>관점: 역할 조회 기본 동작 검증
       *
       * <p>Given: ID가 1인 역할이 존재함 When: getRole(1L) 호출 Then: 해당 역할 정보 반환
       */
      @Test
      @DisplayName("역할 정보를 반환한다")
      void returnsRoleInfo() {
        // given
        var role = role();
        ReflectionTestUtils.setField(role, "id", 1L);
        given(roleRepository.findById(1L)).willReturn(Optional.of(role));

        // when
        var result = roleService.getRole(1L, adminContext());

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo("ROLE_ADMIN");
        assertThat(result.name()).isEqualTo("관리자");
        assertThat(result.description()).isEqualTo("시스템 전체 관리 권한");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 역할 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 역할 단건 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 역할 ID로 조회 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 조회 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 역할이 존재하지 않음 When: getRole(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(roleRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> roleService.getRole(999L, adminContext()))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createRole ====================

  @Nested
  @DisplayName("createRole 메서드는")
  class CreateRole {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 역할 생성 - 정상 케이스
       *
       * <p>시나리오: 유효한 역할 정보로 생성 요청 시 역할이 생성되고 정보가 반환된다.
       *
       * <p>관점: 역할 생성 기본 동작 및 엔티티 저장 검증
       *
       * <p>Given: 중복되지 않는 역할 코드를 가진 생성 커맨드 When: createRole() 호출 Then: 역할이 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("역할을 생성하고 정보를 반환한다")
      void createsAndReturnsRoleInfo() {
        // given
        var command = createRoleCommand();
        var context = adminContext();

        given(roleRepository.existsByCode(command.code())).willReturn(false);
        given(roleRepository.save(any(Role.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Role.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = roleService.createRole(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.code()).isEqualTo(command.code());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Role.class);
        then(roleRepository).should().save(captor.capture());
        var savedRole = captor.getValue();
        assertThat(savedRole.getCode()).isEqualTo(command.code());
        assertThat(savedRole.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 역할 코드로 호출하면")
    class WithDuplicateCode {

      /**
       * 역할 생성 - 코드 중복 예외 케이스
       *
       * <p>시나리오: 이미 존재하는 역할 코드로 생성 요청 시 예외가 발생한다.
       *
       * <p>관점: 역할 코드 유일성 제약 조건 검증
       *
       * <p>Given: 이미 존재하는 역할 코드 "ROLE_NEW" When: createRole() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createRoleCommand();
        var context = adminContext();

        given(roleRepository.existsByCode(command.code())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> roleService.createRole(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateRole ====================

  @Nested
  @DisplayName("updateRole 메서드는")
  class UpdateRole {

    @Nested
    @DisplayName("존재하는 역할을 수정하면")
    class WithExistingRole {

      /**
       * 역할 수정 - 정상 케이스
       *
       * <p>시나리오: 존재하는 역할 정보를 수정하면 변경된 정보가 반환된다.
       *
       * <p>관점: 역할 수정 기본 동작 검증
       *
       * <p>Given: ID가 1인 역할이 존재함 When: updateRole() 호출 Then: 역할 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 역할 정보를 반환한다")
      void updatesAndReturnsRoleInfo() {
        // given
        var role = role();
        ReflectionTestUtils.setField(role, "id", 1L);
        var command = updateRoleCommand();
        var context = adminContext();

        given(roleRepository.findById(1L)).willReturn(Optional.of(role));

        // when
        var result = roleService.updateRole(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.description()).isEqualTo(command.description());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 역할을 수정하면")
    class WithNonExistingRole {

      /**
       * 역할 수정 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 역할을 수정하려고 하면 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 수정 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 역할이 존재하지 않음 When: updateRole() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateRoleCommand();
        var context = adminContext();

        given(roleRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> roleService.updateRole(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteRole ====================

  @Nested
  @DisplayName("deleteRole 메서드는")
  class DeleteRole {

    @Nested
    @DisplayName("존재하는 역할을 삭제하면")
    class WithExistingRole {

      /**
       * 역할 삭제 - 정상 케이스 (Soft Delete)
       *
       * <p>시나리오: 존재하는 역할을 삭제하면 비활성화(soft delete) 처리된다.
       *
       * <p>관점: 역할 삭제 시 물리적 삭제가 아닌 비활성화 처리 검증
       *
       * <p>Given: ID가 1인 역할이 존재하고 사용 중인 사용자가 없음 When: deleteRole() 호출 Then: 역할이 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("역할을 비활성화한다")
      void deactivatesRole() {
        // given
        var role = role();
        ReflectionTestUtils.setField(role, "id", 1L);
        var context = adminContext();

        given(roleRepository.findById(1L)).willReturn(Optional.of(role));
        given(userRepository.existsByRoleId(1L)).willReturn(false);

        // when
        roleService.deleteRole(1L, context);

        // then
        assertThat(role.getActive()).isFalse();
        assertThat(role.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 역할을 삭제하면")
    class WithNonExistingRole {

      /**
       * 역할 삭제 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 역할을 삭제하려고 하면 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 역할이 존재하지 않음 When: deleteRole() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(roleRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> roleService.deleteRole(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("사용 중인 역할을 삭제하면")
    class WithRoleInUse {

      /**
       * 역할 삭제 - 사용 중 예외 케이스
       *
       * <p>시나리오: 사용자에게 할당된 역할을 삭제하려고 하면 예외가 발생한다.
       *
       * <p>관점: 참조 무결성 보장을 위한 삭제 제한 검증 (FK 제약)
       *
       * <p>Given: ID가 1인 역할이 사용자에 의해 사용 중 When: deleteRole() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var role = role();
        ReflectionTestUtils.setField(role, "id", 1L);
        var context = adminContext();

        given(roleRepository.findById(1L)).willReturn(Optional.of(role));
        given(userRepository.existsByRoleId(1L)).willReturn(true);

        // when & then
        assertThatThrownBy(() -> roleService.deleteRole(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
