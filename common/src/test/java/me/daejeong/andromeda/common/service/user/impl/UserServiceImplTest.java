package me.daejeong.andromeda.common.service.user.impl;

import static me.daejeong.andromeda.common.fixture.DepartmentFixture.*;
import static me.daejeong.andromeda.common.fixture.RoleFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UserFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.user.User;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.user.DepartmentRepository;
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

@DisplayName("UserServiceImpl")
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

  @InjectMocks private UserServiceImpl userService;

  @Mock private UserRepository userRepository;
  @Mock private RoleRepository roleRepository;
  @Mock private DepartmentRepository departmentRepository;

  // ==================== getUser ====================

  @Nested
  @DisplayName("getUser 메서드는")
  class GetUser {

    @Nested
    @DisplayName("존재하는 사용자 ID로 조회하면")
    class WithExistingId {

      /**
       * 사용자 단건 조회 - 정상 케이스
       *
       * <p>시나리오: 존재하는 사용자 ID로 조회 시 사용자 정보를 정상적으로 반환한다.
       *
       * <p>관점: 사용자 조회 기본 동작 검증
       *
       * <p>Given: ID가 1인 사용자가 존재함 When: getUser(1L) 호출 Then: 해당 사용자 정보 반환
       */
      @Test
      @DisplayName("사용자 정보를 반환한다")
      void returnsUserInfo() {
        // given
        var user = user();
        ReflectionTestUtils.setField(user, "id", 1L);
        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        // when
        var result = userService.getUser(1L, adminContext());

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.loginId()).isEqualTo("testuser");
        assertThat(result.name()).isEqualTo("테스트 사용자");
        assertThat(result.email()).isEqualTo("testuser@test.com");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 사용자 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 사용자 단건 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 사용자 ID로 조회 시 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 조회 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 사용자가 존재하지 않음 When: getUser(999L) 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        given(userRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.getUser(999L, adminContext()))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createUser ====================

  @Nested
  @DisplayName("createUser 메서드는")
  class CreateUser {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 사용자 생성 - 정상 케이스
       *
       * <p>시나리오: 유효한 사용자 정보로 생성 요청 시 사용자가 생성되고 정보가 반환된다.
       *
       * <p>관점: 사용자 생성 기본 동작 및 엔티티 저장 검증
       *
       * <p>Given: 중복되지 않는 로그인 ID를 가진 생성 커맨드 When: createUser() 호출 Then: 사용자가 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("사용자를 생성하고 정보를 반환한다")
      void createsAndReturnsUserInfo() {
        // given
        var command = createUserCommand();
        var context = adminContext();
        var role = role();
        var department = department();
        ReflectionTestUtils.setField(role, "id", 1L);
        ReflectionTestUtils.setField(department, "id", 1L);

        given(userRepository.existsByLoginId(command.loginId())).willReturn(false);
        given(userRepository.existsByEmail(command.email())).willReturn(false);
        given(roleRepository.findById(command.roleId())).willReturn(Optional.of(role));
        given(departmentRepository.findById(command.departmentId()))
            .willReturn(Optional.of(department));
        given(userRepository.save(any(User.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, User.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = userService.createUser(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.loginId()).isEqualTo(command.loginId());
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.email()).isEqualTo(command.email());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(User.class);
        then(userRepository).should().save(captor.capture());
        var savedUser = captor.getValue();
        assertThat(savedUser.getLoginId()).isEqualTo(command.loginId());
        assertThat(savedUser.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 로그인 ID로 호출하면")
    class WithDuplicateLoginId {

      /**
       * 사용자 생성 - 로그인 ID 중복 예외 케이스
       *
       * <p>시나리오: 이미 존재하는 로그인 ID로 생성 요청 시 예외가 발생한다.
       *
       * <p>관점: 로그인 ID 유일성 제약 조건 검증
       *
       * <p>Given: 이미 존재하는 로그인 ID "newuser" When: createUser() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createUserCommand();
        var context = adminContext();

        given(userRepository.existsByLoginId(command.loginId())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userService.createUser(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("이미 존재하는 이메일로 호출하면")
    class WithDuplicateEmail {

      /**
       * 사용자 생성 - 이메일 중복 예외 케이스
       *
       * <p>시나리오: 이미 존재하는 이메일로 생성 요청 시 예외가 발생한다.
       *
       * <p>관점: 이메일 유일성 제약 조건 검증
       *
       * <p>Given: 이미 존재하는 이메일 "newuser@test.com" When: createUser() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createUserCommand();
        var context = adminContext();

        given(userRepository.existsByLoginId(command.loginId())).willReturn(false);
        given(userRepository.existsByEmail(command.email())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> userService.createUser(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateUser ====================

  @Nested
  @DisplayName("updateUser 메서드는")
  class UpdateUser {

    @Nested
    @DisplayName("존재하는 사용자를 수정하면")
    class WithExistingUser {

      /**
       * 사용자 수정 - 정상 케이스
       *
       * <p>시나리오: 존재하는 사용자 정보를 수정하면 변경된 정보가 반환된다.
       *
       * <p>관점: 사용자 수정 기본 동작 검증
       *
       * <p>Given: ID가 1인 사용자가 존재함 When: updateUser() 호출 Then: 사용자 정보가 수정되고 반환됨
       */
      @Test
      @DisplayName("수정된 사용자 정보를 반환한다")
      void updatesAndReturnsUserInfo() {
        // given
        var user = user();
        var newDepartment = salesDepartment();
        ReflectionTestUtils.setField(user, "id", 1L);
        ReflectionTestUtils.setField(newDepartment, "id", 2L);
        var command = updateUserCommand();
        var context = adminContext();

        given(userRepository.findById(1L)).willReturn(Optional.of(user));
        given(departmentRepository.findById(command.departmentId()))
            .willReturn(Optional.of(newDepartment));

        // when
        var result = userService.updateUser(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo(command.name());
        assertThat(result.email()).isEqualTo(command.email());
        assertThat(result.phone()).isEqualTo(command.phone());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 사용자를 수정하면")
    class WithNonExistingUser {

      /**
       * 사용자 수정 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 사용자를 수정하려고 하면 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 수정 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 사용자가 존재하지 않음 When: updateUser() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateUserCommand();
        var context = adminContext();

        given(userRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.updateUser(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteUser ====================

  @Nested
  @DisplayName("deleteUser 메서드는")
  class DeleteUser {

    @Nested
    @DisplayName("존재하는 사용자를 삭제하면")
    class WithExistingUser {

      /**
       * 사용자 삭제 - 정상 케이스 (Soft Delete)
       *
       * <p>시나리오: 존재하는 사용자를 삭제하면 비활성화(soft delete) 처리된다.
       *
       * <p>관점: 사용자 삭제 시 물리적 삭제가 아닌 비활성화 처리 검증
       *
       * <p>Given: ID가 1인 사용자가 존재함 When: deleteUser() 호출 Then: 사용자가 비활성화됨 (soft delete)
       */
      @Test
      @DisplayName("사용자를 비활성화한다")
      void deactivatesUser() {
        // given
        var user = user();
        ReflectionTestUtils.setField(user, "id", 1L);
        var context = adminContext();

        given(userRepository.findById(1L)).willReturn(Optional.of(user));

        // when
        userService.deleteUser(1L, context);

        // then
        assertThat(user.getActive()).isFalse();
        assertThat(user.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 사용자를 삭제하면")
    class WithNonExistingUser {

      /**
       * 사용자 삭제 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 사용자를 삭제하려고 하면 예외가 발생한다.
       *
       * <p>관점: 존재하지 않는 리소스 삭제 시 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 사용자가 존재하지 않음 When: deleteUser() 호출 Then: BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(userRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> userService.deleteUser(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
