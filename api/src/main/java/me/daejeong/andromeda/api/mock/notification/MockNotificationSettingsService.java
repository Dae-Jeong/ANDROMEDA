package me.daejeong.andromeda.api.mock.notification;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.notification.CreateNotificationTemplateCommand;
import me.daejeong.andromeda.common.dto.notification.NotificationSettingsInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTemplateInfo;
import me.daejeong.andromeda.common.dto.notification.NotificationTypeInfo;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationSettingsCommand;
import me.daejeong.andromeda.common.dto.notification.UpdateNotificationTemplateCommand;
import me.daejeong.andromeda.common.service.notification.NotificationSettingsService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockNotificationSettingsService implements NotificationSettingsService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, NotificationSettingsInfo> userSettings = new ConcurrentHashMap<>();
  private final Map<Long, NotificationTemplateInfo> templates = new ConcurrentHashMap<>();

  public MockNotificationSettingsService() {
    initMockData();
  }

  private void initMockData() {
    // 기본 사용자 설정
    userSettings.put(
        1L,
        NotificationSettingsInfo.builder()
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
        NotificationTemplateInfo.builder()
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
        NotificationTemplateInfo.builder()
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
        NotificationTemplateInfo.builder()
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
  public NotificationSettingsInfo getNotificationSettings(ServiceContext context) {
    return userSettings.computeIfAbsent(
        context.userId(),
        userId ->
            NotificationSettingsInfo.builder()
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
  public NotificationSettingsInfo updateNotificationSettings(
      UpdateNotificationSettingsCommand command, ServiceContext context) {
    NotificationSettingsInfo existing = getNotificationSettings(context);

    Map<String, Boolean> channelSettings = new HashMap<>(existing.channelSettings());
    if (command.channelSettings() != null) {
      channelSettings.putAll(command.channelSettings());
    }

    Map<String, Boolean> typeSettings = new HashMap<>(existing.typeSettings());
    if (command.typeSettings() != null) {
      typeSettings.putAll(command.typeSettings());
    }

    Set<String> receivePriorities =
        command.receivePriorities() != null
            ? command.receivePriorities()
            : existing.receivePriorities();

    NotificationSettingsInfo updated =
        NotificationSettingsInfo.builder()
            .userId(context.userId())
            .channelSettings(channelSettings)
            .typeSettings(typeSettings)
            .receivePriorities(receivePriorities)
            .build();

    userSettings.put(context.userId(), updated);
    return updated;
  }

  @Override
  public List<NotificationTypeInfo> getNotificationTypes(ServiceContext context) {
    return List.of(
        NotificationTypeInfo.builder()
            .code("LOW_STOCK")
            .name("재고 부족")
            .description("재고가 안전재고 수준 이하일 때 알림")
            .category("INVENTORY")
            .defaultEnabled(true)
            .build(),
        NotificationTypeInfo.builder()
            .code("EXPIRING_LOT")
            .name("유통기한 임박")
            .description("LOT의 유통기한이 임박할 때 알림")
            .category("INVENTORY")
            .defaultEnabled(true)
            .build(),
        NotificationTypeInfo.builder()
            .code("PENDING_APPROVAL")
            .name("승인 대기")
            .description("발주 승인이 필요할 때 알림")
            .category("PURCHASE")
            .defaultEnabled(true)
            .build(),
        NotificationTypeInfo.builder()
            .code("PENDING_INSPECTION")
            .name("검수 대기")
            .description("입고 검수가 필요할 때 알림")
            .category("INVENTORY")
            .defaultEnabled(true)
            .build(),
        NotificationTypeInfo.builder()
            .code("ORDER_CONFIRMED")
            .name("주문 확정")
            .description("판매 주문이 확정될 때 알림")
            .category("ORDER")
            .defaultEnabled(true)
            .build(),
        NotificationTypeInfo.builder()
            .code("SHIPMENT_DELIVERED")
            .name("배송 완료")
            .description("배송이 완료될 때 알림")
            .category("ORDER")
            .defaultEnabled(false)
            .build());
  }

  @Override
  public List<NotificationTemplateInfo> getNotificationTemplates(ServiceContext context) {
    return new ArrayList<>(templates.values());
  }

  @Override
  public NotificationTemplateInfo getNotificationTemplate(Long templateId, ServiceContext context) {
    return templates.get(templateId);
  }

  @Override
  public NotificationTemplateInfo createNotificationTemplate(
      CreateNotificationTemplateCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    NotificationTemplateInfo template =
        NotificationTemplateInfo.builder()
            .id(id)
            .type(command.type())
            .titleTemplate(command.titleTemplate())
            .messageTemplate(command.messageTemplate())
            .defaultPriority(command.defaultPriority())
            .active(true)
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    templates.put(id, template);
    return template;
  }

  @Override
  public NotificationTemplateInfo updateNotificationTemplate(
      Long templateId, UpdateNotificationTemplateCommand command, ServiceContext context) {
    NotificationTemplateInfo existing = templates.get(templateId);
    if (existing == null) return null;
    NotificationTemplateInfo updated =
        NotificationTemplateInfo.builder()
            .id(templateId)
            .type(existing.type())
            .titleTemplate(
                command.titleTemplate() != null
                    ? command.titleTemplate()
                    : existing.titleTemplate())
            .messageTemplate(
                command.messageTemplate() != null
                    ? command.messageTemplate()
                    : existing.messageTemplate())
            .defaultPriority(
                command.defaultPriority() != null
                    ? command.defaultPriority()
                    : existing.defaultPriority())
            .active(command.active() != null ? command.active() : existing.active())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .updatedAt(LocalDateTime.now())
            .updatedBy(context.userId())
            .build();
    templates.put(templateId, updated);
    return updated;
  }

  @Override
  public void deleteNotificationTemplate(Long templateId, ServiceContext context) {
    templates.remove(templateId);
  }
}
