package me.daejeong.andromeda.api.service.notification.mock;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.notification.CreateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationSettingsRequest;
import me.daejeong.andromeda.api.dto.request.notification.UpdateNotificationTemplateRequest;
import me.daejeong.andromeda.api.dto.response.notification.NotificationSettingsResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTemplateResponse;
import me.daejeong.andromeda.api.dto.response.notification.NotificationTypeResponse;
import me.daejeong.andromeda.api.service.notification.NotificationSettingsService;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockNotificationSettingsService implements NotificationSettingsService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, NotificationSettingsResponse> userSettings = new ConcurrentHashMap<>();
  private final Map<Long, NotificationTemplateResponse> templates = new ConcurrentHashMap<>();

  public MockNotificationSettingsService() {
    initMockData();
  }

  private void initMockData() {
    // 기본 사용자 설정
    userSettings.put(
        1L,
        NotificationSettingsResponse.builder()
            .userId(1L)
            .channelSettings(Map.of("WEB", true, "EMAIL", true, "SMS", false))
            .typeSettings(
                Map.of(
                    "LOW_STOCK",
                    true,
                    "EXPIRING_LOT",
                    true,
                    "PENDING_APPROVAL",
                    true,
                    "ORDER_CONFIRMED",
                    true))
            .receivePriorities(Set.of("HIGH", "MEDIUM", "LOW"))
            .build());

    // 기본 템플릿
    templates.put(
        1L,
        NotificationTemplateResponse.builder()
            .id(1L)
            .type("LOW_STOCK")
            .titleTemplate("재고 부족 경고")
            .messageTemplate(
                "{productName}의 재고가 {availableQuantity}개로 안전재고({safetyStock}개) 수준 이하입니다")
            .defaultPriority("HIGH")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());
    templates.put(
        2L,
        NotificationTemplateResponse.builder()
            .id(2L)
            .type("EXPIRING_LOT")
            .titleTemplate("유통기한 임박")
            .messageTemplate("{lotNumber}의 유통기한이 {daysUntilExpiration}일 이내입니다")
            .defaultPriority("HIGH")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());
    templates.put(
        3L,
        NotificationTemplateResponse.builder()
            .id(3L)
            .type("PENDING_APPROVAL")
            .titleTemplate("승인 대기")
            .messageTemplate("{orderNumber} 발주가 승인 대기 중입니다")
            .defaultPriority("MEDIUM")
            .active(true)
            .createdAt(LocalDateTime.now().minusDays(30))
            .createdBy(1L)
            .build());
  }

  @Override
  public NotificationSettingsResponse getNotificationSettings(RequestContext context) {
    return userSettings.computeIfAbsent(
        context.userId(),
        userId ->
            NotificationSettingsResponse.builder()
                .userId(userId)
                .channelSettings(Map.of("WEB", true, "EMAIL", false, "SMS", false))
                .typeSettings(
                    Map.of(
                        "LOW_STOCK",
                        true,
                        "EXPIRING_LOT",
                        true,
                        "PENDING_APPROVAL",
                        true,
                        "ORDER_CONFIRMED",
                        true))
                .receivePriorities(Set.of("HIGH", "MEDIUM"))
                .build());
  }

  @Override
  public NotificationSettingsResponse updateNotificationSettings(
      UpdateNotificationSettingsRequest request, RequestContext context) {
    NotificationSettingsResponse existing = getNotificationSettings(context);

    Map<String, Boolean> channelSettings = new HashMap<>(existing.channelSettings());
    if (request.channelSettings() != null) {
      channelSettings.putAll(request.channelSettings());
    }

    Map<String, Boolean> typeSettings = new HashMap<>(existing.typeSettings());
    if (request.typeSettings() != null) {
      typeSettings.putAll(request.typeSettings());
    }

    Set<String> receivePriorities =
        request.receivePriorities() != null
            ? request.receivePriorities()
            : existing.receivePriorities();

    NotificationSettingsResponse updated =
        NotificationSettingsResponse.builder()
            .userId(context.userId())
            .channelSettings(channelSettings)
            .typeSettings(typeSettings)
            .receivePriorities(receivePriorities)
            .build();

    userSettings.put(context.userId(), updated);
    return updated;
  }

  @Override
  public List<NotificationTypeResponse> getNotificationTypes(RequestContext context) {
    return List.of(
        NotificationTypeResponse.builder()
            .code("LOW_STOCK")
            .name("재고 부족")
            .description("재고가 안전재고 수준 이하일 때 알림")
            .category("INVENTORY")
            .defaultEnabled(true)
            .build(),
        NotificationTypeResponse.builder()
            .code("EXPIRING_LOT")
            .name("유통기한 임박")
            .description("LOT의 유통기한이 임박할 때 알림")
            .category("INVENTORY")
            .defaultEnabled(true)
            .build(),
        NotificationTypeResponse.builder()
            .code("PENDING_APPROVAL")
            .name("승인 대기")
            .description("발주 승인이 필요할 때 알림")
            .category("PURCHASE")
            .defaultEnabled(true)
            .build(),
        NotificationTypeResponse.builder()
            .code("PENDING_INSPECTION")
            .name("검수 대기")
            .description("입고 검수가 필요할 때 알림")
            .category("INVENTORY")
            .defaultEnabled(true)
            .build(),
        NotificationTypeResponse.builder()
            .code("ORDER_CONFIRMED")
            .name("주문 확정")
            .description("판매 주문이 확정될 때 알림")
            .category("ORDER")
            .defaultEnabled(true)
            .build(),
        NotificationTypeResponse.builder()
            .code("SHIPMENT_DELIVERED")
            .name("배송 완료")
            .description("배송이 완료될 때 알림")
            .category("ORDER")
            .defaultEnabled(false)
            .build());
  }

  @Override
  public List<NotificationTemplateResponse> getNotificationTemplates(RequestContext context) {
    return new ArrayList<>(templates.values());
  }

  @Override
  public NotificationTemplateResponse getNotificationTemplate(
      Long templateId, RequestContext context) {
    return templates.get(templateId);
  }

  @Override
  public NotificationTemplateResponse createNotificationTemplate(
      CreateNotificationTemplateRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    NotificationTemplateResponse template =
        NotificationTemplateResponse.builder()
            .id(id)
            .type(request.type())
            .titleTemplate(request.titleTemplate())
            .messageTemplate(request.messageTemplate())
            .defaultPriority(request.defaultPriority())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    templates.put(id, template);
    return template;
  }

  @Override
  public NotificationTemplateResponse updateNotificationTemplate(
      Long templateId, UpdateNotificationTemplateRequest request, RequestContext context) {
    NotificationTemplateResponse existing = templates.get(templateId);
    if (existing == null) return null;
    NotificationTemplateResponse updated =
        NotificationTemplateResponse.builder()
            .id(templateId)
            .type(existing.type())
            .titleTemplate(
                request.titleTemplate() != null
                    ? request.titleTemplate()
                    : existing.titleTemplate())
            .messageTemplate(
                request.messageTemplate() != null
                    ? request.messageTemplate()
                    : existing.messageTemplate())
            .defaultPriority(
                request.defaultPriority() != null
                    ? request.defaultPriority()
                    : existing.defaultPriority())
            .active(request.active() != null ? request.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    templates.put(templateId, updated);
    return updated;
  }

  @Override
  public void deleteNotificationTemplate(Long templateId, RequestContext context) {
    templates.remove(templateId);
  }
}
