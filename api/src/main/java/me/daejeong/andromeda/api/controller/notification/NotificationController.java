package me.daejeong.andromeda.api.controller.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.response.notification.NotificationCountResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationResponse;
import me.daejeong.andromeda.api.dto.search.NotificationSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 알림 관리 API
 *
 * <p>알림 목록 조회, 읽음 처리, 삭제 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

  // private final NotificationService notificationService;

  /** 알림 목록 조회 */
  @GetMapping
  public ApiResponse<List<NotificationResponse>> getNotifications(
      @ModelAttribute NotificationSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("NotificationService 구현 필요");
  }

  /** 알림 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<NotificationResponse> getNotification(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("NotificationService 구현 필요");
  }

  /** 읽지 않은 알림 개수 조회 */
  @GetMapping("/unread-count")
  public ApiResponse<NotificationCountResponse> getUnreadCount(@Context RequestContext context) {
    throw new UnsupportedOperationException("NotificationService 구현 필요");
  }

  /** 알림 읽음 처리 */
  @PostMapping("/{id}/read")
  public ApiResponse<NotificationResponse> markAsRead(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("NotificationService 구현 필요");
  }

  /** 전체 알림 읽음 처리 */
  @PostMapping("/read-all")
  public ApiResponse<Void> markAllAsRead(@Context RequestContext context) {
    throw new UnsupportedOperationException("NotificationService 구현 필요");
  }

  /** 알림 삭제 */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteNotification(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("NotificationService 구현 필요");
  }
}
