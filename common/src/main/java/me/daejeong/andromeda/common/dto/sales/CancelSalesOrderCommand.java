package me.daejeong.andromeda.common.dto.sales;

import lombok.Builder;

/**
 * 판매 주문 취소 커맨드
 *
 * @param cancellationReason 취소 사유
 */
@Builder
public record CancelSalesOrderCommand(String cancellationReason) {}
