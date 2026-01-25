package me.daejeong.andromeda.common.service.notification.impl;

import static me.daejeong.andromeda.common.fixture.NotificationFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.notification.Notification;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.notification.NotificationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("NotificationServiceImpl")
@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

  @InjectMocks private NotificationServiceImpl notificationService;

  @Mock private NotificationRepository notificationRepository;

  // ==================== getNotification ====================

  @Nested
  @DisplayName("getNotification 메서드는")
  class GetNotification {

    @Nested
    @DisplayName("존재하는 알림 ID와 본인 알림이면")
    class WithExistingIdAndOwner {

      /**
       * 알림 단건 조회 - 정상
       *
       * <p>시나리오: 사용자가 본인 소유의 알림을 ID로 조회하는 경우
       *
       * <p>관점: 알림 조회 시 본인 소유 검증과 함께 정상적으로 알림 정보가 반환되는지 확인
       *
       * <p>Given: ID가 1인 알림이 존재하고 본인 소유임 When: getNotification(1L, context) 호출 Then: 해당 알림 정보 반환
       */
      @Test
      @DisplayName("알림 정보를 반환한다")
      void returnsNotificationInfo() {
        // given
        var notification = notification();
        ReflectionTestUtils.setField(notification, "id", 1L);
        var context = userContext(1L); // recipientId와 동일

        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        // when
        var result = notificationService.getNotification(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.type()).isEqualTo("LOW_STOCK");
        assertThat(result.title()).isEqualTo("재고 부족 알림");
        assertThat(result.priority()).isEqualTo("HIGH");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 알림 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 알림 단건 조회 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 알림 ID로 조회를 시도하는 경우
       *
       * <p>관점: 존재하지 않는 리소스에 대한 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 알림이 존재하지 않음 When: getNotification(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = userContext();
        given(notificationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> notificationService.getNotification(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("본인 소유가 아닌 알림을 조회하면")
    class WithNonOwner {

      /**
       * 알림 단건 조회 - 예외 (접근 권한 없음)
       *
       * <p>시나리오: 다른 사용자 소유의 알림을 조회하려는 경우
       *
       * <p>관점: 본인 소유가 아닌 알림에 대한 접근 제어 검증
       *
       * <p>Given: ID가 1인 알림이 존재하지만 다른 사용자 소유임 When: getNotification(1L, context) 호출 Then:
       * BusinessException 발생 (접근 권한 없음)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var notification = notification(1L); // recipientId = 1
        ReflectionTestUtils.setField(notification, "id", 1L);
        var context = userContext(999L); // 다른 사용자

        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        // when & then
        assertThatThrownBy(() -> notificationService.getNotification(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createNotification ====================

  @Nested
  @DisplayName("createNotification 메서드는")
  class CreateNotification {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 알림 생성 - 정상
       *
       * <p>시나리오: 유효한 커맨드로 새 알림을 생성하는 경우
       *
       * <p>관점: 알림 엔티티가 올바르게 생성되고 저장되는지 검증
       *
       * <p>Given: 유효한 알림 생성 커맨드 When: createNotification() 호출 Then: 알림이 생성되고 정보가 반환됨
       */
      @Test
      @DisplayName("알림을 생성하고 정보를 반환한다")
      void createsAndReturnsNotificationInfo() {
        // given
        var command = createNotificationCommand();

        given(notificationRepository.save(any(Notification.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, Notification.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = notificationService.createNotification(command);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.type()).isEqualTo(command.type());
        assertThat(result.title()).isEqualTo(command.title());
        assertThat(result.message()).isEqualTo(command.message());
        assertThat(result.priority()).isEqualTo(command.priority());
        assertThat(result.read()).isFalse();

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(Notification.class);
        then(notificationRepository).should().save(captor.capture());
        var savedNotification = captor.getValue();
        assertThat(savedNotification.getType()).isEqualTo(command.type());
        assertThat(savedNotification.getRecipientId()).isEqualTo(command.recipientId());
      }
    }
  }

  // ==================== markAsRead ====================

  @Nested
  @DisplayName("markAsRead 메서드는")
  class MarkAsRead {

    @Nested
    @DisplayName("존재하는 본인 알림을 읽음 처리하면")
    class WithExistingOwnNotification {

      /**
       * 알림 읽음 처리 - 정상
       *
       * <p>시나리오: 본인 소유의 알림을 읽음 상태로 변경하는 경우
       *
       * <p>관점: 알림의 읽음 상태와 읽은 시간이 올바르게 업데이트되는지 검증
       *
       * <p>Given: ID가 1인 본인 소유 알림이 존재함 When: markAsRead(1L, context) 호출 Then: 알림이 읽음 처리되고 정보가 반환됨
       */
      @Test
      @DisplayName("읽음 처리된 알림 정보를 반환한다")
      void marksAsReadAndReturnsInfo() {
        // given
        var notification = notification();
        ReflectionTestUtils.setField(notification, "id", 1L);
        var context = userContext(1L); // recipientId와 동일

        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        // when
        var result = notificationService.markAsRead(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.read()).isTrue();
        assertThat(result.readAt()).isNotNull();
        assertThat(notification.getRead()).isTrue();
      }
    }

    @Nested
    @DisplayName("존재하지 않는 알림을 읽음 처리하면")
    class WithNonExistingNotification {

      /**
       * 알림 읽음 처리 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 알림을 읽음 처리하려는 경우
       *
       * <p>관점: 존재하지 않는 리소스에 대한 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 알림이 존재하지 않음 When: markAsRead(999L, context) 호출 Then: BusinessException
       * 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = userContext();
        given(notificationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> notificationService.markAsRead(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteNotification ====================

  @Nested
  @DisplayName("deleteNotification 메서드는")
  class DeleteNotification {

    @Nested
    @DisplayName("존재하는 본인 알림을 삭제하면")
    class WithExistingOwnNotification {

      /**
       * 알림 삭제 - 정상
       *
       * <p>시나리오: 본인 소유의 알림을 삭제하는 경우
       *
       * <p>관점: 본인 소유 검증 후 알림이 정상적으로 삭제되는지 검증
       *
       * <p>Given: ID가 1인 본인 소유 알림이 존재함 When: deleteNotification(1L, context) 호출 Then: 알림이 삭제됨
       */
      @Test
      @DisplayName("알림을 삭제한다")
      void deletesNotification() {
        // given
        var notification = notification();
        ReflectionTestUtils.setField(notification, "id", 1L);
        var context = userContext(1L); // recipientId와 동일

        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        // when
        notificationService.deleteNotification(1L, context);

        // then
        then(notificationRepository).should().delete(notification);
      }
    }

    @Nested
    @DisplayName("존재하지 않는 알림을 삭제하면")
    class WithNonExistingNotification {

      /**
       * 알림 삭제 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 알림을 삭제하려는 경우
       *
       * <p>관점: 존재하지 않는 리소스에 대한 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 알림이 존재하지 않음 When: deleteNotification(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = userContext();
        given(notificationRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> notificationService.deleteNotification(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }

    @Nested
    @DisplayName("본인 소유가 아닌 알림을 삭제하면")
    class WithNonOwner {

      /**
       * 알림 삭제 - 예외 (접근 권한 없음)
       *
       * <p>시나리오: 다른 사용자 소유의 알림을 삭제하려는 경우
       *
       * <p>관점: 본인 소유가 아닌 알림에 대한 접근 제어 검증
       *
       * <p>Given: ID가 1인 알림이 존재하지만 다른 사용자 소유임 When: deleteNotification(1L, context) 호출 Then:
       * BusinessException 발생 (접근 권한 없음)
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var notification = notification(1L); // recipientId = 1
        ReflectionTestUtils.setField(notification, "id", 1L);
        var context = userContext(999L); // 다른 사용자

        given(notificationRepository.findById(1L)).willReturn(Optional.of(notification));

        // when & then
        assertThatThrownBy(() -> notificationService.deleteNotification(1L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== getUnreadCount ====================

  @Nested
  @DisplayName("getUnreadCount 메서드는")
  class GetUnreadCount {

    @Nested
    @DisplayName("읽지 않은 알림이 있으면")
    class WithUnreadNotifications {

      /**
       * 읽지 않은 알림 개수 조회 - 정상 (알림 존재)
       *
       * <p>시나리오: 사용자에게 읽지 않은 알림이 있는 경우 개수를 조회
       *
       * <p>관점: 특정 사용자의 읽지 않은 알림 개수가 정확히 반환되는지 검증
       *
       * <p>Given: 사용자에게 읽지 않은 알림이 5개 있음 When: getUnreadCount(context) 호출 Then: 읽지 않은 알림 개수 5 반환
       */
      @Test
      @DisplayName("읽지 않은 알림 개수를 반환한다")
      void returnsUnreadCount() {
        // given
        var context = userContext(1L);
        given(notificationRepository.countByRecipientIdAndReadFalse(1L)).willReturn(5L);

        // when
        var result = notificationService.getUnreadCount(context);

        // then
        assertThat(result.unreadCount()).isEqualTo(5L);
      }
    }

    @Nested
    @DisplayName("읽지 않은 알림이 없으면")
    class WithNoUnreadNotifications {

      /**
       * 읽지 않은 알림 개수 조회 - 경계 (알림 없음)
       *
       * <p>시나리오: 사용자에게 읽지 않은 알림이 없는 경우 개수를 조회
       *
       * <p>관점: 읽지 않은 알림이 없을 때 0이 반환되는지 검증 (경계값)
       *
       * <p>Given: 사용자에게 읽지 않은 알림이 없음 When: getUnreadCount(context) 호출 Then: 0 반환
       */
      @Test
      @DisplayName("0을 반환한다")
      void returnsZero() {
        // given
        var context = userContext(1L);
        given(notificationRepository.countByRecipientIdAndReadFalse(1L)).willReturn(0L);

        // when
        var result = notificationService.getUnreadCount(context);

        // then
        assertThat(result.unreadCount()).isEqualTo(0L);
      }
    }
  }

  // ==================== markAllAsRead ====================

  @Nested
  @DisplayName("markAllAsRead 메서드는")
  class MarkAllAsRead {

    @Nested
    @DisplayName("호출하면")
    class WhenCalled {

      /**
       * 모든 알림 읽음 처리 - 정상
       *
       * <p>시나리오: 사용자의 모든 알림을 일괄 읽음 처리하는 경우
       *
       * <p>관점: 특정 사용자의 모든 알림에 대해 읽음 처리 메서드가 호출되는지 검증
       *
       * <p>Given: 사용자 컨텍스트 When: markAllAsRead(context) 호출 Then: 해당 사용자의 모든 알림이 읽음 처리됨
       */
      @Test
      @DisplayName("모든 알림을 읽음 처리한다")
      void marksAllAsRead() {
        // given
        var context = userContext(1L);

        // when
        notificationService.markAllAsRead(context);

        // then
        then(notificationRepository).should().markAllAsReadByRecipientId(1L);
      }
    }
  }
}
