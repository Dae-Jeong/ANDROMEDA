package me.daejeong.andromeda.common.dto.outbound;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 출고 정보
 *
 * @param id 출고 ID
 * @param shipmentNumber 출고 번호
 * @param salesOrderId 판매 주문 ID
 * @param salesOrderNumber 주문 번호
 * @param customerId 고객 ID
 * @param customerCode 고객 코드
 * @param customerName 고객 이름
 * @param status 출고 상태
 * @param carrier 운송사
 * @param trackingNumber 송장 번호
 * @param deliveryAddress 배송 주소
 * @param notes 비고
 * @param items 품목 목록
 * @param shippedAt 출고일시
 * @param shippedBy 출고자 ID
 * @param shippedByName 출고자 이름
 * @param deliveredAt 배송 완료일시
 * @param receivedBy 수령인
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record OutboundShipmentInfo(
    Long id,
    String shipmentNumber,
    Long salesOrderId,
    String salesOrderNumber,
    Long customerId,
    String customerCode,
    String customerName,
    String status,
    String carrier,
    String trackingNumber,
    String deliveryAddress,
    String notes,
    List<OutboundShipmentItemInfo> items,
    LocalDateTime shippedAt,
    Long shippedBy,
    String shippedByName,
    LocalDateTime deliveredAt,
    String receivedBy,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
