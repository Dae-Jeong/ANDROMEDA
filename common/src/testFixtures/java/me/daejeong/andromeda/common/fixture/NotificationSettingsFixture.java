package me.daejeong.andromeda.common.fixture;

import java.util.Map;
import java.util.Set;
import me.daejeong.andromeda.common.domain.notification.NotificationSettings;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationSettingsCommand;

/** 알림 설정 테스트 픽스처 */
public class NotificationSettingsFixture {

  // ========== Entity ==========

  /** 기본 알림 설정 엔티티 생성 */
  public static NotificationSettings notificationSettings() {
    return NotificationSettings.builder().userId(1L).build();
  }

  /** 특정 사용자의 알림 설정 생성 */
  public static NotificationSettings notificationSettings(Long userId) {
    return NotificationSettings.builder().userId(userId).build();
  }

  // ========== Command ==========

  /** 알림 설정 수정 커맨드 */
  public static UpdateNotificationSettingsCommand updateNotificationSettingsCommand() {
    return UpdateNotificationSettingsCommand.builder()
        .channelSettings(Map.of("WEB", true, "EMAIL", true, "SMS", false))
        .typeSettings(Map.of("LOW_STOCK", true, "PURCHASE_ORDER_PENDING", true))
        .receivePriorities(Set.of("HIGH", "URGENT"))
        .build();
  }

  /** 커스텀 알림 설정 수정 커맨드 */
  public static UpdateNotificationSettingsCommand updateNotificationSettingsCommand(
      Map<String, Boolean> channelSettings,
      Map<String, Boolean> typeSettings,
      Set<String> receivePriorities) {
    return UpdateNotificationSettingsCommand.builder()
        .channelSettings(channelSettings)
        .typeSettings(typeSettings)
        .receivePriorities(receivePriorities)
        .build();
  }
}
