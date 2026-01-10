package me.daejeong.andromeda.api.dto.response.outbound;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 배송 추적 응답 DTO
 *
 * <p>외부 배송 API 연동 결과
 */
@Builder
public record ShipmentTrackingResponse(
    /* 출고 ID */
    Long shipmentId,

    /* 송장 번호 */
    String trackingNumber,

    /* 운송사 */
    String carrier,

    /* 현재 배송 상태 */
    String currentStatus,

    /* 예상 도착일시 */
    LocalDateTime estimatedDeliveryAt,

    /* 추적 이력 */
    List<TrackingEventResponse> events) {

  /** 추적 이벤트 응답 DTO */
  @Builder
  public record TrackingEventResponse(
      /* 이벤트 일시 */
      LocalDateTime eventAt,

      /* 이벤트 상태 */
      String status,

      /* 위치 */
      String location,

      /* 설명 */
      String description) {}
}
