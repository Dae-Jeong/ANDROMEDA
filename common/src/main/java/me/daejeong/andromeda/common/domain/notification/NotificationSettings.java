package me.daejeong.andromeda.common.domain.notification;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 알림 설정 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationSettings {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  /** 사용자 ID */
  @Column(nullable = false, unique = true)
  private Long userId;

  /** 채널별 활성화 설정 (JSON) */
  @Column(columnDefinition = "TEXT")
  private String channelSettingsJson;

  /** 알림 유형별 활성화 설정 (JSON) */
  @Column(columnDefinition = "TEXT")
  private String typeSettingsJson;

  /** 수신할 알림 우선순위 (JSON) */
  @Column(columnDefinition = "TEXT")
  private String receivePrioritiesJson;

  /** 생성일시 */
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdAt;

  /** 수정일시 */
  private LocalDateTime updatedAt;

  /** 수정자 ID */
  private Long updatedBy;

  @Transient private Map<String, Boolean> channelSettings;

  @Transient private Map<String, Boolean> typeSettings;

  @Transient private Set<String> receivePriorities;

  @Builder
  public NotificationSettings(Long userId) {
    this.userId = userId;
    this.channelSettingsJson = "{}";
    this.typeSettingsJson = "{}";
    this.receivePrioritiesJson = "[]";
    this.createdAt = LocalDateTime.now();
  }

  /** 설정 업데이트 */
  public void update(
      Map<String, Boolean> channelSettings,
      Map<String, Boolean> typeSettings,
      Set<String> receivePriorities,
      Long updatedBy) {
    this.channelSettings = channelSettings != null ? channelSettings : new HashMap<>();
    this.typeSettings = typeSettings != null ? typeSettings : new HashMap<>();
    this.receivePriorities = receivePriorities != null ? receivePriorities : new HashSet<>();
    this.updatedBy = updatedBy;
    this.updatedAt = LocalDateTime.now();
    // JSON 변환은 Repository 레벨에서 처리
  }

  @PreUpdate
  public void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }

  /** 사용자 소유 확인 */
  public boolean isOwnedBy(Long userId) {
    return this.userId.equals(userId);
  }
}
