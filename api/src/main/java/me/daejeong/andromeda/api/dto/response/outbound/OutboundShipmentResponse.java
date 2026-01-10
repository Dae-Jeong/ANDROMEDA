package me.daejeong.andromeda.api.dto.response.outbound;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 출고 응답 DTO
 *
 * <p>상태 흐름: PENDING → SHIPPED → DELIVERED
 */
@Builder
public record OutboundShipmentResponse(
    /* 출고 ID */
    Long id,

    /* 출고 번호 (자동 생성, 예: OS-2024-00001) */
    String shipmentNumber,

    /* 판매 주문 ID */
    Long salesOrderId,

    /* 주문 번호 */
    String salesOrderNumber,

    /* 고객 ID */
    Long customerId,

    /* 고객 코드 */
    String customerCode,

    /* 고객 이름 */
    String customerName,

    /* 출고 상태 (PENDING, SHIPPED, DELIVERED, CANCELLED) */
    String status,

    /* 운송사 */
    String carrier,

    /* 송장 번호 */
    String trackingNumber,

    /* 배송 주소 */
    String deliveryAddress,

    /* 비고 */
    String notes,

    /* 품목 목록 */
    List<OutboundShipmentItemResponse> items,

    /* 출고일시 */
    LocalDateTime shippedAt,

    /* 출고자 ID */
    Long shippedBy,

    /* 출고자 이름 */
    String shippedByName,

    /* 배송 완료일시 */
    LocalDateTime deliveredAt,

    /* 수령인 */
    String receivedBy,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
