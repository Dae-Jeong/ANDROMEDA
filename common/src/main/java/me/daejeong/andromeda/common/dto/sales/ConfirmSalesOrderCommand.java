package me.daejeong.andromeda.common.dto.sales;

import lombok.Builder;

/**
 * 판매 주문 확정 커맨드
 *
 * @param confirmNotes 확정 메모
 */
@Builder
public record ConfirmSalesOrderCommand(String confirmNotes) {}
