package me.daejeong.andromeda.common.repository.notification;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.notification.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 알림 Repository */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

  /** 수신자의 알림 조회 */
  Optional<Notification> findByIdAndRecipientId(Long id, Long recipientId);

  /** 수신자의 읽지 않은 알림 개수 */
  long countByRecipientIdAndReadFalse(Long recipientId);

  /** 수신자의 전체 알림 읽음 처리 */
  @Modifying
  @Query(
      "UPDATE Notification n SET n.read = true, n.readAt = CURRENT_TIMESTAMP WHERE n.recipientId = :recipientId AND n.read = false")
  void markAllAsReadByRecipientId(@Param("recipientId") Long recipientId);

  /** 수신자의 알림 목록 조회 */
  List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId);
}
