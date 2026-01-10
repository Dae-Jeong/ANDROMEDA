package me.daejeong.andromeda.api.dto.response.analytics;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 대시보드 알림 응답 DTO
 *
 * <p>사용: GET /dashboard/alerts
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>대시보드에서 즉시 조치가 필요한 항목 표시
 *   <li>우선순위별 그룹화
 *   <li>빠른 이동을 위한 참조 링크 제공
 * </ul>
 */
@Builder
public record DashboardAlertsResponse(
    /* 전체 알림 수 */
    Integer totalCount,

    /* 긴급 (HIGH) 알림 수 */
    Integer highPriorityCount,

    /* 보통 (MEDIUM) 알림 수 */
    Integer mediumPriorityCount,

    /* 낮음 (LOW) 알림 수 */
    Integer lowPriorityCount,

    /* 알림 목록 (우선순위, 생성일시 순) */
    List<DashboardAlert> alerts) {

  /** 대시보드 알림 */
  @Builder
  public record DashboardAlert(
      /* 알림 유형 */
      String alertType,

      /* 우선순위 (HIGH, MEDIUM, LOW) */
      String priority,

      /* 알림 제목 */
      String title,

      /* 알림 내용 */
      String message,

      /* 관련 항목 수 */
      Integer itemCount,

      /* 참조 타입 (PURCHASE_ORDER, INBOUND_RECEIPT, INVENTORY 등) */
      String referenceType,

      /* 참조 ID (단일 항목인 경우) */
      Long referenceId,

      /* 액션 URL (프론트엔드 라우팅용) */
      String actionUrl,

      /* 생성일시 */
      LocalDateTime createdAt) {}

  /** 알림 유형 상수 */
  public static final String ALERT_LOW_STOCK = "LOW_STOCK";

  public static final String ALERT_EXPIRING_LOT = "EXPIRING_LOT";
  public static final String ALERT_PENDING_APPROVAL = "PENDING_APPROVAL";
  public static final String ALERT_PENDING_INSPECTION = "PENDING_INSPECTION";
  public static final String ALERT_PENDING_PICKING = "PENDING_PICKING";
  public static final String ALERT_DELAYED_DELIVERY = "DELAYED_DELIVERY";
  public static final String ALERT_OVERDUE_PAYMENT = "OVERDUE_PAYMENT";
}
