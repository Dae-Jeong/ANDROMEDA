package me.daejeong.andromeda.common.dto.purchase;

import lombok.Builder;

/**
 * 발주서 반려 커맨드
 *
 * @param rejectionReason 반려 사유
 */
@Builder
public record RejectPurchaseOrderCommand(String rejectionReason) {}
