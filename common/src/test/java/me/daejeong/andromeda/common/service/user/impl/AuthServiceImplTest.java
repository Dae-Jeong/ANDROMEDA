package me.daejeong.andromeda.common.service.user.impl;

import static me.daejeong.andromeda.common.fixture.AuthFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UserFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.dto.user.RefreshTokenCommand;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.user.UserRepository;
import me.daejeong.andromeda.common.support.PasswordEncoder;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("AuthServiceImpl")
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

  @InjectMocks private AuthServiceImpl authService;

  @Mock private UserRepository userRepository;
  @Mock private PasswordEncoder passwordEncoder;

  // ==================== getCurrentUser ====================

  @Nested
  @DisplayName("getCurrentUser 메서드는")
  class GetCurrentUser {

    @Nested
    @DisplayName("존재하는 사용자로 호출하면")
    class WithExistingUser {

      /**
       * 현재 사용자 조회 - 정상 케이스
       *
       * <p>시나리오: 인증된 컨텍스트로 현재 사용자 정보를 조회한다.
       *
       * <p>관점: 인증된 사용자의 자기 정보 조회 기본 동작 검증
       *
       * <p>Given: context의 userId가 1인 사용자가 존재함 When: getCurrentUser() 호출 Then: 해당 사용자 정보 반환
       */
      @Test
      @DisplayName("현재 사용자 정보를 반환한다")
      void returnsCurrentUserInfo() {
        // given
        var user = user();
        ServiceContext context = userContext(1L);
        ReflectionTestUtils.setField(user, "id", 1L);
        given(userRepository.findById(context.userId())).willReturn(Optional.of(user));

        // when
        var result = authService.getCurrentUser(context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.loginId()).isEqualTo("testuser");
        assertThat(result.name()).isEqualTo("테스트 사용자");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 사용자로 호출하면")
    class WithNonExistingUser {

      /**
       * 현재 사용자 조회 - 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 사용자 ID로 현재 사용자 조회 시 예외가 발생한다.
       *
       * <p>관점: 컨텍스트의 userId가 유효하지 않은 경우 예외 처리 검증
       *
       * <p>Given: context의 userId가 999인 사용자가 존재하지 않음 When: getCurrentUser() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        ServiceContext context = userContext(999L);
        given(userRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.getCurrentUser(context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== login ====================

  @Nested
  @DisplayName("login 메서드는")
  class Login {

    @Nested
    @DisplayName("유효한 자격 증명으로 호출하면")
    class WithValidCredentials {

      /**
       * 로그인 - 정상 케이스
       *
       * <p>시나리오: 유효한 로그인 ID와 비밀번호로 로그인 시 토큰 정보가 반환된다.
       *
       * <p>관점: 로그인 기본 동작 및 토큰 발급 검증
       *
       * <p>Given: 로그인 ID "testuser", 비밀번호 "password123"인 활성화된 사용자가 존재함 When: login() 호출 Then: 토큰
       * 정보와 사용자 정보가 반환됨
       */
      @Test
      @DisplayName("토큰 정보와 사용자 정보를 반환한다")
      void returnsLoginInfo() {
        // given
        var command = loginCommand();
        var user = user();
        ReflectionTestUtils.setField(user, "id", 1L);

        given(userRepository.findByLoginId(command.loginId())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(command.password(), user.getPassword())).willReturn(true);

        // when
        var result = authService.login(command);

        // then
        assertThat(result.accessToken()).isNotBlank();
        assertThat(result.refreshToken()).isNotBlank();
        assertThat(result.tokenType()).isEqualTo("Bearer");
        assertThat(result.expiresIn()).isEqualTo(3600L);
        assertThat(result.user()).isNotNull();
        assertThat(result.user().id()).isEqualTo(1L);
        assertThat(result.user().loginId()).isEqualTo("testuser");
      }

      /**
       * 로그인 - 마지막 로그인 시간 업데이트 검증
       *
       * <p>시나리오: 로그인 성공 시 마지막 로그인 시간이 업데이트된다.
       *
       * <p>관점: 로그인 시 lastLoginAt 필드 업데이트 검증
       *
       * <p>Given: 유효한 사용자가 존재함 When: login() 호출 Then: 사용자의 lastLoginAt이 업데이트됨
       */
      @Test
      @DisplayName("마지막 로그인 시간을 업데이트한다")
      void updatesLastLoginAt() {
        // given
        var command = loginCommand();
        var user = user();
        ReflectionTestUtils.setField(user, "id", 1L);
        var beforeLogin = user.getLastLoginAt();

        given(userRepository.findByLoginId(command.loginId())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(command.password(), user.getPassword())).willReturn(true);

        // when
        authService.login(command);

        // then
        assertThat(user.getLastLoginAt()).isNotNull();
        assertThat(user.getLastLoginAt()).isNotEqualTo(beforeLogin);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 사용자로 호출하면")
    class WithNonExistingUser {

      /**
       * 로그인 - 존재하지 않는 사용자 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 로그인 ID로 로그인 시도 시 예외가 발생한다.
       *
       * <p>관점: 잘못된 자격 증명에 대한 예외 처리 검증 (보안상 사용자 존재 여부 노출 방지)
       *
       * <p>Given: 로그인 ID "nonexistent"인 사용자가 존재하지 않음 When: login() 호출 Then: BusinessException 발생
       * (AUTH_001)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = loginCommand("nonexistent", "password123");

        given(userRepository.findByLoginId(command.loginId())).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.login(command)).isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("잘못된 비밀번호로 호출하면")
    class WithInvalidPassword {

      /**
       * 로그인 - 잘못된 비밀번호 예외 케이스
       *
       * <p>시나리오: 올바른 로그인 ID에 잘못된 비밀번호로 로그인 시도 시 예외가 발생한다.
       *
       * <p>관점: 비밀번호 검증 실패에 대한 예외 처리 검증
       *
       * <p>Given: 로그인 ID "testuser"가 존재하지만 비밀번호가 일치하지 않음 When: login() 호출 Then: BusinessException
       * 발생 (AUTH_001)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = loginCommand("testuser", "wrongpassword");
        var user = user();
        ReflectionTestUtils.setField(user, "id", 1L);

        given(userRepository.findByLoginId(command.loginId())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(command.password(), user.getPassword())).willReturn(false);

        // when & then
        assertThatThrownBy(() -> authService.login(command)).isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("비활성화된 사용자로 호출하면")
    class WithInactiveUser {

      /**
       * 로그인 - 비활성화된 사용자 예외 케이스
       *
       * <p>시나리오: 비활성화된 사용자로 로그인 시도 시 예외가 발생한다.
       *
       * <p>관점: 비활성화된 계정에 대한 접근 제어 검증
       *
       * <p>Given: 로그인 ID "testuser"가 존재하지만 비활성화 상태임 When: login() 호출 Then: BusinessException 발생
       * (AUTH_001)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = loginCommand();
        var user = user();
        ReflectionTestUtils.setField(user, "id", 1L);
        user.deactivate(1L); // 사용자 비활성화

        given(userRepository.findByLoginId(command.loginId())).willReturn(Optional.of(user));
        given(passwordEncoder.matches(command.password(), user.getPassword())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> authService.login(command)).isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== logout ====================

  @Nested
  @DisplayName("logout 메서드는")
  class Logout {

    @Nested
    @DisplayName("존재하는 사용자로 호출하면")
    class WithExistingUser {

      /**
       * 로그아웃 - 정상 케이스
       *
       * <p>시나리오: 유효한 사용자 컨텍스트로 로그아웃 시 정상적으로 처리된다.
       *
       * <p>관점: 로그아웃 기본 동작 검증
       *
       * <p>Given: context의 userId가 1인 사용자가 존재함 When: logout() 호출 Then: 예외 없이 정상 처리됨
       */
      @Test
      @DisplayName("정상적으로 처리된다")
      void completesSuccessfully() {
        // given
        var user = user();
        ServiceContext context = userContext(1L);
        ReflectionTestUtils.setField(user, "id", 1L);

        given(userRepository.findById(context.userId())).willReturn(Optional.of(user));

        // when & then
        assertThatCode(() -> authService.logout(context)).doesNotThrowAnyException();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 사용자로 호출하면")
    class WithNonExistingUser {

      /**
       * 로그아웃 - 존재하지 않는 사용자 예외 케이스
       *
       * <p>시나리오: 존재하지 않는 사용자 ID로 로그아웃 시도 시 예외가 발생한다.
       *
       * <p>관점: 유효하지 않은 컨텍스트에 대한 예외 처리 검증
       *
       * <p>Given: context의 userId가 999인 사용자가 존재하지 않음 When: logout() 호출 Then: BusinessException 발생
       * (USER_001)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        ServiceContext context = userContext(999L);

        given(userRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> authService.logout(context)).isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== refresh ====================

  @Nested
  @DisplayName("refresh 메서드는")
  class Refresh {

    @Nested
    @DisplayName("유효한 토큰으로 호출하면")
    class WithValidToken {

      /**
       * 토큰 갱신 - 정상 케이스
       *
       * <p>시나리오: 유효한 Refresh Token으로 갱신 요청 시 새로운 토큰 정보가 반환된다.
       *
       * <p>관점: 토큰 갱신 기본 동작 검증
       *
       * <p>Given: 유효한 형식의 Refresh Token이 주어짐 When: refresh() 호출 Then: 새로운 Access Token과 Refresh
       * Token이 반환됨
       */
      @Test
      @DisplayName("새로운 토큰 정보를 반환한다")
      void returnsNewTokenInfo() {
        // given
        var command = RefreshTokenCommand.builder().refreshToken("refresh_token_123").build();

        // when
        var result = authService.refresh(command);

        // then
        assertThat(result.accessToken()).isNotBlank();
        assertThat(result.refreshToken()).isNotBlank();
        assertThat(result.tokenType()).isEqualTo("Bearer");
        assertThat(result.expiresIn()).isEqualTo(3600L);
      }
    }

    @Nested
    @DisplayName("null 토큰으로 호출하면")
    class WithNullToken {

      /**
       * 토큰 갱신 - null 토큰 예외 케이스
       *
       * <p>시나리오: null Refresh Token으로 갱신 요청 시 예외가 발생한다.
       *
       * <p>관점: 유효하지 않은 토큰에 대한 예외 처리 검증
       *
       * <p>Given: Refresh Token이 null임 When: refresh() 호출 Then: BusinessException 발생 (AUTH_003)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = RefreshTokenCommand.builder().refreshToken(null).build();

        // when & then
        assertThatThrownBy(() -> authService.refresh(command))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("빈 토큰으로 호출하면")
    class WithBlankToken {

      /**
       * 토큰 갱신 - 빈 토큰 예외 케이스
       *
       * <p>시나리오: 빈 문자열 Refresh Token으로 갱신 요청 시 예외가 발생한다.
       *
       * <p>관점: 빈 토큰에 대한 예외 처리 검증
       *
       * <p>Given: Refresh Token이 빈 문자열임 When: refresh() 호출 Then: BusinessException 발생 (AUTH_003)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = RefreshTokenCommand.builder().refreshToken("").build();

        // when & then
        assertThatThrownBy(() -> authService.refresh(command))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("유효하지 않은 형식의 토큰으로 호출하면")
    class WithInvalidFormatToken {

      /**
       * 토큰 갱신 - 유효하지 않은 형식의 토큰 예외 케이스
       *
       * <p>시나리오: 잘못된 형식의 Refresh Token으로 갱신 요청 시 예외가 발생한다.
       *
       * <p>관점: 토큰 형식 검증에 대한 예외 처리 검증
       *
       * <p>Given: 유효하지 않은 형식의 Refresh Token이 주어짐 When: refresh() 호출 Then: BusinessException 발생
       * (AUTH_003)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = RefreshTokenCommand.builder().refreshToken("invalid_token_format").build();

        // when & then
        assertThatThrownBy(() -> authService.refresh(command))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
