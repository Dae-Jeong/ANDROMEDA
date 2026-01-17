package me.daejeong.andromeda.common.dto.purchase;

import lombok.Builder;

/**
 * 발주서 승인 커맨드
 *
 * @param approvalNotes 승인 메모
 */
@Builder
public record ApprovePurchaseOrderCommand(String approvalNotes) {}
