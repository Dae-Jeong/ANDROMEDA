package me.daejeong.andromeda.common.dto.purchase;

import lombok.Builder;

/**
 * 발주서 취소 커맨드
 *
 * @param cancellationReason 취소 사유
 */
@Builder
public record CancelPurchaseOrderCommand(String cancellationReason) {}
