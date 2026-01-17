package me.daejeong.andromeda.api.controller.notification;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.notification.NotificationDocs;
import me.daejeong.andromeda.api.dto.response.notification.NotificationCountResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationResponse;
import me.daejeong.andromeda.api.dto.search.NotificationSearchCriteria;
import me.daejeong.andromeda.api.mapper.notification.NotificationMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.notification.NotificationService;
import org.springframework.http.ResponseEntity;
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

  private final NotificationService notificationService;
  private final NotificationMapper notificationMapper;

  /** 알림 목록 조회 */
  @ApiDocs(NotificationDocs.GetNotifications.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<NotificationResponse>>> getNotifications(
      @ModelAttribute NotificationSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = notificationMapper.toCondition(criteria);
    var pageRequest = notificationMapper.toPageRequest(page);
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationService.getNotifications(condition, pageRequest, serviceContext);
    return ApiResponse.ok(notificationMapper.toNotificationResponseList(result));
  }

  /** 알림 상세 조회 */
  @ApiDocs(NotificationDocs.GetNotification.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<NotificationResponse>> getNotification(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationService.getNotification(id, serviceContext);
    return ApiResponse.ok(notificationMapper.toResponse(result));
  }

  /** 읽지 않은 알림 개수 조회 */
  @ApiDocs(NotificationDocs.GetUnreadCount.class)
  @GetMapping("/unread-count")
  public ResponseEntity<ApiBody<NotificationCountResponse>> getUnreadCount(
      @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationService.getUnreadCount(serviceContext);
    return ApiResponse.ok(notificationMapper.toResponse(result));
  }

  /** 알림 읽음 처리 */
  @ApiDocs(NotificationDocs.MarkAsRead.class)
  @PostMapping("/{id}/read")
  public ResponseEntity<ApiBody<NotificationResponse>> markAsRead(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    var result = notificationService.markAsRead(id, serviceContext);
    return ApiResponse.ok(notificationMapper.toResponse(result));
  }

  /** 전체 알림 읽음 처리 */
  @ApiDocs(NotificationDocs.MarkAllAsRead.class)
  @PostMapping("/read-all")
  public ResponseEntity<Void> markAllAsRead(@Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    notificationService.markAllAsRead(serviceContext);
    return ApiResponse.noContent();
  }

  /** 알림 삭제 */
  @ApiDocs(NotificationDocs.DeleteNotification.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteNotification(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = notificationMapper.toServiceContext(context);
    notificationService.deleteNotification(id, serviceContext);
    return ApiResponse.noContent();
  }
}
