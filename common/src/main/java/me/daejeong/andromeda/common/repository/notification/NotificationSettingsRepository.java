package me.daejeong.andromeda.common.repository.notification;

import java.util.Optional;
import me.daejeong.andromeda.common.domain.notification.NotificationSettings;
import org.springframework.data.jpa.repository.JpaRepository;

/** 알림 설정 Repository */
public interface NotificationSettingsRepository extends JpaRepository<NotificationSettings, Long> {

  /** 사용자 ID로 설정 조회 */
  Optional<NotificationSettings> findByUserId(Long userId);
}
