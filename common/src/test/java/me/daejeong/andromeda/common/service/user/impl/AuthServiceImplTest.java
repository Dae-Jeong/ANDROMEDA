package me.daejeong.andromeda.common.service.user.impl;

import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static me.daejeong.andromeda.common.fixture.UserFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.user.UserRepository;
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

  // ==================== getCurrentUser ====================

  @Nested
  @DisplayName("getCurrentUser 메서드는")
  class GetCurrentUser {

    @Nested
    @DisplayName("존재하는 사용자로 호출하면")
    class WithExistingUser {

      /** Given: context의 userId가 1인 사용자가 존재함 When: getCurrentUser() 호출 Then: 해당 사용자 정보 반환 */
      @Test
      @DisplayName("현재 사용자 정보를 반환한다")
      void returnsCurrentUserInfo() {
        // given
        var user = user();
        var context = userContext(1L);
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
       * Given: context의 userId가 999인 사용자가 존재하지 않음 When: getCurrentUser() 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = userContext(999L);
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

    /**
     * Given: 로그인 커맨드가 주어짐 When: login() 호출 Then: UnsupportedOperationException 발생 (미구현 - 인증 로직은 별도
     * 구현 필요)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // when & then
      assertThatThrownBy(() -> authService.login(null))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== logout ====================

  @Nested
  @DisplayName("logout 메서드는")
  class Logout {

    /**
     * Given: 컨텍스트가 주어짐 When: logout() 호출 Then: UnsupportedOperationException 발생 (미구현 - 세션/토큰 관리 로직
     * 필요)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // given
      var context = adminContext();

      // when & then
      assertThatThrownBy(() -> authService.logout(context))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }

  // ==================== refresh ====================

  @Nested
  @DisplayName("refresh 메서드는")
  class Refresh {

    /**
     * Given: 토큰 갱신 커맨드가 주어짐 When: refresh() 호출 Then: UnsupportedOperationException 발생 (미구현 - 토큰 관리
     * 로직 필요)
     */
    @Test
    @DisplayName("호출하면 UnsupportedOperationException이 발생한다 (미구현)")
    void notImplemented_throwsException() {
      // when & then
      assertThatThrownBy(() -> authService.refresh(null))
          .isInstanceOf(UnsupportedOperationException.class)
          .hasMessage("Not implemented yet");
    }
  }
}
