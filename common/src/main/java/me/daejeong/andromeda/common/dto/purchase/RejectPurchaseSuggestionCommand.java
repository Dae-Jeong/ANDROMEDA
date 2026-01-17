package me.daejeong.andromeda.common.dto.purchase;

import lombok.Builder;

/**
 * 발주 제안 거부 커맨드
 *
 * @param rejectionReason 거부 사유
 */
@Builder
public record RejectPurchaseSuggestionCommand(String rejectionReason) {}
