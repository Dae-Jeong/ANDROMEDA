package me.daejeong.andromeda.common.domain.notification;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 알림 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 수신자 사용자 ID */
  @Column(nullable = false)
  private Long recipientId;

  /** 알림 유형 (LOW_STOCK, PURCHASE_ORDER_PENDING, SYSTEM 등) */
  @Column(nullable = false)
  private String type;

  /** 알림 제목 */
  @Column(nullable = false)
  private String title;

  /** 알림 내용 */
  @Column(nullable = false, columnDefinition = "TEXT")
  private String message;

  /** 우선순위 (LOW, NORMAL, HIGH, URGENT) */
  @Column(nullable = false)
  private String priority;

  /** 참조 엔티티 유형 (PURCHASE_ORDER, STOCK_LEVEL 등) */
  private String referenceType;

  /** 참조 엔티티 ID */
  private Long referenceId;

  /** 참조 번호 (예: PO-2024-001) */
  private String referenceNumber;

  /** 읽음 여부 */
  @Column(nullable = false)
  private Boolean read = false;

  /** 읽은 시각 */
  private LocalDateTime readAt;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Builder
  public Notification(
      Long recipientId,
      String type,
      String title,
      String message,
      String priority,
      String referenceType,
      Long referenceId,
      String referenceNumber) {
    this.recipientId = recipientId;
    this.type = type;
    this.title = title;
    this.message = message;
    this.priority = priority;
    this.referenceType = referenceType;
    this.referenceId = referenceId;
    this.referenceNumber = referenceNumber;
    this.read = false;
    this.createdAt = LocalDateTime.now();
  }

  /** 읽음 처리 */
  public void markAsRead() {
    this.read = true;
    this.readAt = LocalDateTime.now();
  }

  /** 수신자 확인 */
  public boolean isOwnedBy(Long userId) {
    return this.recipientId.equals(userId);
  }
}
