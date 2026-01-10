package me.daejeong.andromeda.api.dto.response.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 판매 주문 응답 DTO
 *
 * <p>상태 흐름: PENDING → CONFIRMED → SHIPPED → DELIVERED (or CANCELLED)
 */
@Builder
public record SalesOrderResponse(
    /* 주문 ID */
    Long id,

    /* 주문 번호 (자동 생성, 예: SO-2024-00001) */
    String orderNumber,

    /* 고객 ID */
    Long customerId,

    /* 고객 코드 */
    String customerCode,

    /* 고객 이름 */
    String customerName,

    /* 주문 상태 (PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED) */
    String status,

    /* 요청 배송일 */
    LocalDate requestedDeliveryDate,

    /* 배송 주소 */
    String deliveryAddress,

    /* 주문 총액 */
    BigDecimal totalAmount,

    /* 비고 */
    String notes,

    /* 품목 목록 */
    List<SalesOrderItemResponse> items,

    /* 확정자 ID */
    Long confirmedBy,

    /* 확정자 이름 */
    String confirmedByName,

    /* 확정일시 */
    LocalDateTime confirmedAt,

    /* 생성일시 */
    LocalDateTime createdAt,

    /* 생성자 ID */
    Long createdBy,

    /* 생성자 이름 */
    String createdByName,

    /* 수정일시 */
    LocalDateTime updatedAt,

    /* 수정자 ID */
    Long updatedBy) {}
