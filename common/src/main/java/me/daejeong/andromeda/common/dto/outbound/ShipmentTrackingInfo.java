package me.daejeong.andromeda.common.dto.outbound;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 배송 추적 정보
 *
 * @param shipmentId 출고 ID
 * @param trackingNumber 송장 번호
 * @param carrier 운송사
 * @param currentStatus 현재 배송 상태
 * @param estimatedDeliveryAt 예상 도착일시
 * @param events 추적 이력
 */
@Builder
public record ShipmentTrackingInfo(
    Long shipmentId,
    String trackingNumber,
    String carrier,
    String currentStatus,
    LocalDateTime estimatedDeliveryAt,
    List<TrackingEventInfo> events) {

  /**
   * 추적 이벤트 정보
   *
   * @param eventAt 이벤트 일시
   * @param status 이벤트 상태
   * @param location 위치
   * @param description 설명
   */
  @Builder
  public record TrackingEventInfo(
      LocalDateTime eventAt, String status, String location, String description) {}
}
