package me.daejeong.andromeda.common.dto.purchase;

import java.util.List;
import lombok.Builder;

/**
 * 발주 제안 일괄 승인 커맨드
 *
 * @param suggestionIds 승인할 발주 제안 ID 목록
 * @param approvalNotes 승인 메모 (공통 적용)
 */
@Builder
public record BulkApprovePurchaseSuggestionCommand(
    List<Long> suggestionIds, String approvalNotes) {}
