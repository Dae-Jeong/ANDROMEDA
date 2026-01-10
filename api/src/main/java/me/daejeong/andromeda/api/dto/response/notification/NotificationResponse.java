package me.daejeong.andromeda.api.dto.response.notification;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 알림 응답 DTO
 *
 * <p>알림 유형:
 *
 * <ul>
 *   <li>LOW_STOCK: 재고 부족
 *   <li>EXPIRING_LOT: 유통기한 임박
 *   <li>PENDING_APPROVAL: 승인 대기
 *   <li>PENDING_INSPECTION: 검수 대기
 *   <li>ORDER_CONFIRMED: 주문 확정
 *   <li>SHIPMENT_DELIVERED: 배송 완료
 * </ul>
 */
@Builder
public record NotificationResponse(
    /* 알림 ID */
    Long id,

    /* 알림 유형 */
    String type,

    /* 알림 제목 */
    String title,

    /* 알림 내용 */
    String message,

    /* 우선순위 (HIGH, MEDIUM, LOW) */
    String priority,

    /* 참조 타입 (PURCHASE_ORDER, INBOUND_RECEIPT, SALES_ORDER 등) */
    String referenceType,

    /* 참조 ID */
    Long referenceId,

    /* 참조 번호 */
    String referenceNumber,

    /* 읽음 여부 */
    Boolean read,

    /* 읽은 시각 */
    LocalDateTime readAt,

    /* 생성일시 */
    LocalDateTime createdAt) {}
