package me.daejeong.andromeda.common.repository.notification;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.notification.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

/** 알림 템플릿 Repository */
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

  /** 타입으로 템플릿 조회 */
  Optional<NotificationTemplate> findByType(String type);

  /** 타입 존재 여부 확인 */
  boolean existsByType(String type);

  /** 활성 템플릿 목록 조회 */
  List<NotificationTemplate> findByActiveTrue();
}
