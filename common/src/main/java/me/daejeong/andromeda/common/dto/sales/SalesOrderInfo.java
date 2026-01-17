package me.daejeong.andromeda.common.dto.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Builder;

/**
 * 판매 주문 정보
 *
 * @param id 주문 ID
 * @param orderNumber 주문 번호
 * @param customerId 고객 ID
 * @param customerCode 고객 코드
 * @param customerName 고객 이름
 * @param status 주문 상태
 * @param requestedDeliveryDate 요청 배송일
 * @param deliveryAddress 배송 주소
 * @param totalAmount 주문 총액
 * @param notes 비고
 * @param items 품목 목록
 * @param confirmedBy 확정자 ID
 * @param confirmedByName 확정자 이름
 * @param confirmedAt 확정일시
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param createdByName 생성자 이름
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record SalesOrderInfo(
    Long id,
    String orderNumber,
    Long customerId,
    String customerCode,
    String customerName,
    String status,
    LocalDate requestedDeliveryDate,
    String deliveryAddress,
    BigDecimal totalAmount,
    String notes,
    List<SalesOrderItemInfo> items,
    Long confirmedBy,
    String confirmedByName,
    LocalDateTime confirmedAt,
    LocalDateTime createdAt,
    Long createdBy,
    String createdByName,
    LocalDateTime updatedAt,
    Long updatedBy) {}
