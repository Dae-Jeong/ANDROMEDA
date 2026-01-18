package me.daejeong.andromeda.common.domain.notification;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 알림 템플릿 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationTemplate {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 알림 유형 코드 */
  @Column(nullable = false, unique = true)
  private String type;

  /** 제목 템플릿 */
  @Column(nullable = false)
  private String titleTemplate;

  /** 내용 템플릿 */
  @Column(nullable = false, columnDefinition = "TEXT")
  private String messageTemplate;

  /** 기본 우선순위 */
  @Column(nullable = false)
  private String defaultPriority;

  /** 활성 여부 */
  @Column(nullable = false)
  private Boolean active = true;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 생성자 ID */
  @Column(updatable = false)
  private Long createdBy;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Builder
  public NotificationTemplate(
      String type,
      String titleTemplate,
      String messageTemplate,
      String defaultPriority,
      Long createdBy) {
    this.type = type;
    this.titleTemplate = titleTemplate;
    this.messageTemplate = messageTemplate;
    this.defaultPriority = defaultPriority;
    this.active = true;
    this.createdAt = LocalDateTime.now();
    this.createdBy = createdBy;
  }

  /** 템플릿 수정 */
  public void update(
      String titleTemplate,
      String messageTemplate,
      String defaultPriority,
      Boolean active,
      Long updatedBy) {
    this.titleTemplate = titleTemplate;
    this.messageTemplate = messageTemplate;
    this.defaultPriority = defaultPriority;
    this.active = active != null ? active : this.active;
    this.updatedBy = updatedBy;
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  /** 비활성화 */
  public void deactivate(Long updatedBy) {
    this.active = false;
    this.updatedBy = updatedBy;
  }
}
