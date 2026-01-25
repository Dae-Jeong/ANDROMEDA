package me.daejeong.andromeda.common.service.notification.impl;

import static me.daejeong.andromeda.common.fixture.NotificationSettingsFixture.*;
import static me.daejeong.andromeda.common.fixture.NotificationTemplateFixture.*;
import static me.daejeong.andromeda.common.fixture.ServiceContextFixture.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.notification.NotificationSettings;
import me.daejeong.andromeda.common.domain.notification.NotificationTemplate;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.repository.notification.NotificationSettingsRepository;
import me.daejeong.andromeda.common.repository.notification.NotificationTemplateRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@DisplayName("NotificationSettingsServiceImpl")
@ExtendWith(MockitoExtension.class)
class NotificationSettingsServiceImplTest {

  @InjectMocks private NotificationSettingsServiceImpl notificationSettingsService;

  @Mock private NotificationSettingsRepository notificationSettingsRepository;
  @Mock private NotificationTemplateRepository notificationTemplateRepository;

  // ==================== getNotificationSettings ====================

  @Nested
  @DisplayName("getNotificationSettings 메서드는")
  class GetNotificationSettings {

    @Nested
    @DisplayName("설정이 존재하는 사용자가 조회하면")
    class WithExistingSettings {

      /**
       * 알림 설정 조회 - 정상 (설정 존재)
       *
       * <p>시나리오: 이미 알림 설정이 존재하는 사용자가 설정을 조회하는 경우
       *
       * <p>관점: 기존 설정이 정상적으로 반환되는지 검증
       *
       * <p>Given: 사용자의 알림 설정이 존재함 When: getNotificationSettings(context) 호출 Then: 해당 설정 정보 반환
       */
      @Test
      @DisplayName("알림 설정 정보를 반환한다")
      void returnsNotificationSettingsInfo() {
        // given
        var settings = notificationSettings(1L);
        ReflectionTestUtils.setField(settings, "id", 1L);
        var context = userContext(1L);

        given(notificationSettingsRepository.findByUserId(1L)).willReturn(Optional.of(settings));

        // when
        var result = notificationSettingsService.getNotificationSettings(context);

        // then
        assertThat(result.userId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("설정이 존재하지 않는 사용자가 조회하면")
    class WithNonExistingSettings {

      /**
       * 알림 설정 조회 - 정상 (설정 미존재, 자동 생성)
       *
       * <p>시나리오: 알림 설정이 없는 사용자가 설정을 조회하는 경우
       *
       * <p>관점: 설정이 없을 때 기본 설정이 자동 생성되어 반환되는지 검증
       *
       * <p>Given: 사용자의 알림 설정이 존재하지 않음 When: getNotificationSettings(context) 호출 Then: 새 설정이 생성되어
       * 반환됨
       */
      @Test
      @DisplayName("새 설정을 생성하고 반환한다")
      void createsAndReturnsDefaultSettings() {
        // given
        var context = userContext(1L);

        given(notificationSettingsRepository.findByUserId(1L)).willReturn(Optional.empty());
        given(notificationSettingsRepository.save(any(NotificationSettings.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, NotificationSettings.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = notificationSettingsService.getNotificationSettings(context);

        // then
        assertThat(result.userId()).isEqualTo(1L);

        // verify save was called
        var captor = ArgumentCaptor.forClass(NotificationSettings.class);
        then(notificationSettingsRepository).should().save(captor.capture());
        var savedSettings = captor.getValue();
        assertThat(savedSettings.getUserId()).isEqualTo(1L);
      }
    }
  }

  // ==================== updateNotificationSettings ====================

  @Nested
  @DisplayName("updateNotificationSettings 메서드는")
  class UpdateNotificationSettings {

    @Nested
    @DisplayName("설정이 존재하는 사용자가 수정하면")
    class WithExistingSettings {

      /**
       * 알림 설정 수정 - 정상 (설정 존재)
       *
       * <p>시나리오: 기존 알림 설정이 있는 사용자가 설정을 수정하는 경우
       *
       * <p>관점: 기존 설정이 정상적으로 업데이트되는지 검증
       *
       * <p>Given: 사용자의 알림 설정이 존재함 When: updateNotificationSettings(command, context) 호출 Then: 설정이
       * 수정되고 정보가 반환됨
       */
      @Test
      @DisplayName("수정된 알림 설정 정보를 반환한다")
      void updatesAndReturnsNotificationSettingsInfo() {
        // given
        var settings = notificationSettings(1L);
        ReflectionTestUtils.setField(settings, "id", 1L);
        var command = updateNotificationSettingsCommand();
        var context = userContext(1L);

        given(notificationSettingsRepository.findByUserId(1L)).willReturn(Optional.of(settings));

        // when
        var result = notificationSettingsService.updateNotificationSettings(command, context);

        // then
        assertThat(result.userId()).isEqualTo(1L);
      }
    }

    @Nested
    @DisplayName("설정이 존재하지 않는 사용자가 수정하면")
    class WithNonExistingSettings {

      /**
       * 알림 설정 수정 - 정상 (설정 미존재, 자동 생성 후 수정)
       *
       * <p>시나리오: 알림 설정이 없는 사용자가 설정을 수정하려는 경우
       *
       * <p>관점: 설정이 없을 때 기본 설정 생성 후 수정 내용이 적용되는지 검증
       *
       * <p>Given: 사용자의 알림 설정이 존재하지 않음 When: updateNotificationSettings(command, context) 호출 Then: 새
       * 설정이 생성되고 수정 후 반환됨
       */
      @Test
      @DisplayName("새 설정을 생성하고 수정한 정보를 반환한다")
      void createsAndUpdatesAndReturnsSettings() {
        // given
        var command = updateNotificationSettingsCommand();
        var context = userContext(1L);

        given(notificationSettingsRepository.findByUserId(1L)).willReturn(Optional.empty());
        given(notificationSettingsRepository.save(any(NotificationSettings.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, NotificationSettings.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = notificationSettingsService.updateNotificationSettings(command, context);

        // then
        assertThat(result.userId()).isEqualTo(1L);
      }
    }
  }

  // ==================== getNotificationTemplate ====================

  @Nested
  @DisplayName("getNotificationTemplate 메서드는")
  class GetNotificationTemplate {

    @Nested
    @DisplayName("존재하는 템플릿 ID로 조회하면")
    class WithExistingId {

      /**
       * 알림 템플릿 단건 조회 - 정상
       *
       * <p>시나리오: 관리자가 존재하는 템플릿을 ID로 조회하는 경우
       *
       * <p>관점: 템플릿 정보가 정상적으로 반환되는지 검증
       *
       * <p>Given: ID가 1인 템플릿이 존재함 When: getNotificationTemplate(1L, context) 호출 Then: 해당 템플릿 정보 반환
       */
      @Test
      @DisplayName("템플릿 정보를 반환한다")
      void returnsNotificationTemplateInfo() {
        // given
        var template = notificationTemplate();
        ReflectionTestUtils.setField(template, "id", 1L);
        var context = adminContext();

        given(notificationTemplateRepository.findById(1L)).willReturn(Optional.of(template));

        // when
        var result = notificationSettingsService.getNotificationTemplate(1L, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.type()).isEqualTo("LOW_STOCK");
        assertThat(result.defaultPriority()).isEqualTo("HIGH");
      }
    }

    @Nested
    @DisplayName("존재하지 않는 템플릿 ID로 조회하면")
    class WithNonExistingId {

      /**
       * 알림 템플릿 단건 조회 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 템플릿 ID로 조회를 시도하는 경우
       *
       * <p>관점: 존재하지 않는 리소스에 대한 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 템플릿이 존재하지 않음 When: getNotificationTemplate(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();
        given(notificationTemplateRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> notificationSettingsService.getNotificationTemplate(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== createNotificationTemplate ====================

  @Nested
  @DisplayName("createNotificationTemplate 메서드는")
  class CreateNotificationTemplate {

    @Nested
    @DisplayName("유효한 커맨드로 호출하면")
    class WithValidCommand {

      /**
       * 알림 템플릿 생성 - 정상
       *
       * <p>시나리오: 중복되지 않는 타입으로 새 템플릿을 생성하는 경우
       *
       * <p>관점: 템플릿 엔티티가 올바르게 생성되고 저장되는지 검증
       *
       * <p>Given: 중복되지 않는 타입을 가진 생성 커맨드 When: createNotificationTemplate() 호출 Then: 템플릿이 생성되고 정보가
       * 반환됨
       */
      @Test
      @DisplayName("템플릿을 생성하고 정보를 반환한다")
      void createsAndReturnsNotificationTemplateInfo() {
        // given
        var command = createNotificationTemplateCommand();
        var context = adminContext();

        given(notificationTemplateRepository.existsByType(command.type())).willReturn(false);
        given(notificationTemplateRepository.save(any(NotificationTemplate.class)))
            .willAnswer(
                invocation -> {
                  var saved = invocation.getArgument(0, NotificationTemplate.class);
                  ReflectionTestUtils.setField(saved, "id", 1L);
                  return saved;
                });

        // when
        var result = notificationSettingsService.createNotificationTemplate(command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.type()).isEqualTo(command.type());
        assertThat(result.titleTemplate()).isEqualTo(command.titleTemplate());
        assertThat(result.defaultPriority()).isEqualTo(command.defaultPriority());

        // verify save was called with correct entity
        var captor = ArgumentCaptor.forClass(NotificationTemplate.class);
        then(notificationTemplateRepository).should().save(captor.capture());
        var savedTemplate = captor.getValue();
        assertThat(savedTemplate.getType()).isEqualTo(command.type());
        assertThat(savedTemplate.getCreatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("이미 존재하는 타입으로 호출하면")
    class WithDuplicateType {

      /**
       * 알림 템플릿 생성 - 예외 (중복 타입)
       *
       * <p>시나리오: 이미 존재하는 타입으로 템플릿을 생성하려는 경우
       *
       * <p>관점: 중복 타입에 대한 비즈니스 규칙 검증
       *
       * <p>Given: 이미 존재하는 타입 "LOW_STOCK" When: createNotificationTemplate() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = createNotificationTemplateCommand();
        var context = adminContext();

        given(notificationTemplateRepository.existsByType(command.type())).willReturn(true);

        // when & then
        assertThatThrownBy(
                () -> notificationSettingsService.createNotificationTemplate(command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== updateNotificationTemplate ====================

  @Nested
  @DisplayName("updateNotificationTemplate 메서드는")
  class UpdateNotificationTemplate {

    @Nested
    @DisplayName("존재하는 템플릿을 수정하면")
    class WithExistingTemplate {

      /**
       * 알림 템플릿 수정 - 정상
       *
       * <p>시나리오: 존재하는 템플릿의 내용을 수정하는 경우
       *
       * <p>관점: 템플릿 엔티티의 필드가 올바르게 업데이트되는지 검증
       *
       * <p>Given: ID가 1인 템플릿이 존재함 When: updateNotificationTemplate() 호출 Then: 템플릿이 수정되고 정보가 반환됨
       */
      @Test
      @DisplayName("수정된 템플릿 정보를 반환한다")
      void updatesAndReturnsNotificationTemplateInfo() {
        // given
        var template = notificationTemplate();
        ReflectionTestUtils.setField(template, "id", 1L);
        var command = updateNotificationTemplateCommand();
        var context = adminContext();

        given(notificationTemplateRepository.findById(1L)).willReturn(Optional.of(template));

        // when
        var result = notificationSettingsService.updateNotificationTemplate(1L, command, context);

        // then
        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.titleTemplate()).isEqualTo(command.titleTemplate());
        assertThat(result.messageTemplate()).isEqualTo(command.messageTemplate());
        assertThat(result.defaultPriority()).isEqualTo(command.defaultPriority());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 템플릿을 수정하면")
    class WithNonExistingTemplate {

      /**
       * 알림 템플릿 수정 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 템플릿을 수정하려는 경우
       *
       * <p>관점: 존재하지 않는 리소스에 대한 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 템플릿이 존재하지 않음 When: updateNotificationTemplate() 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var command = updateNotificationTemplateCommand();
        var context = adminContext();

        given(notificationTemplateRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () ->
                    notificationSettingsService.updateNotificationTemplate(999L, command, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }

  // ==================== deleteNotificationTemplate ====================

  @Nested
  @DisplayName("deleteNotificationTemplate 메서드는")
  class DeleteNotificationTemplate {

    @Nested
    @DisplayName("존재하는 템플릿을 삭제하면")
    class WithExistingTemplate {

      /**
       * 알림 템플릿 삭제 - 정상 (소프트 삭제)
       *
       * <p>시나리오: 존재하는 템플릿을 삭제(비활성화)하는 경우
       *
       * <p>관점: 물리적 삭제가 아닌 논리적 삭제(비활성화)가 수행되는지 검증
       *
       * <p>Given: ID가 1인 템플릿이 존재함 When: deleteNotificationTemplate(1L, context) 호출 Then: 템플릿이 비활성화됨
       * (soft delete)
       */
      @Test
      @DisplayName("템플릿을 비활성화한다")
      void deactivatesNotificationTemplate() {
        // given
        var template = notificationTemplate();
        ReflectionTestUtils.setField(template, "id", 1L);
        var context = adminContext();

        given(notificationTemplateRepository.findById(1L)).willReturn(Optional.of(template));

        // when
        notificationSettingsService.deleteNotificationTemplate(1L, context);

        // then
        assertThat(template.getActive()).isFalse();
        assertThat(template.getUpdatedBy()).isEqualTo(context.userId());
      }
    }

    @Nested
    @DisplayName("존재하지 않는 템플릿을 삭제하면")
    class WithNonExistingTemplate {

      /**
       * 알림 템플릿 삭제 - 예외 (존재하지 않는 ID)
       *
       * <p>시나리오: 존재하지 않는 템플릿을 삭제하려는 경우
       *
       * <p>관점: 존재하지 않는 리소스에 대한 적절한 예외 처리 검증
       *
       * <p>Given: ID가 999인 템플릿이 존재하지 않음 When: deleteNotificationTemplate(999L, context) 호출 Then:
       * BusinessException 발생
       */
      @Test
      @DisplayName("BusinessException을 던진다")
      void throwsBusinessException() {
        // given
        var context = adminContext();

        given(notificationTemplateRepository.findById(999L)).willReturn(Optional.empty());

        // when & then
        assertThatThrownBy(
                () -> notificationSettingsService.deleteNotificationTemplate(999L, context))
            .isInstanceOf(BusinessException.class);
      }
    }
  }
}
