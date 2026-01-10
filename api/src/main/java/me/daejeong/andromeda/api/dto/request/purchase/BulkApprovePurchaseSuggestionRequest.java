package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

/**
 * 발주 제안 일괄 승인 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>다수의 발주 제안을 한 번에 승인하여 효율성 증대
 *   <li>각 제안별로 개별 PurchaseOrder 생성 (1 제안 = 1 발주서)
 *   <li>일부 실패 시 성공한 건만 처리 (부분 성공 허용)
 * </ul>
 */
@Builder
public record BulkApprovePurchaseSuggestionRequest(
    /* 승인할 발주 제안 ID 목록 */
    @NotEmpty(message = "최소 1개 이상의 발주 제안을 선택해야 합니다")
        @Size(max = 100, message = "한 번에 최대 100개까지 승인 가능합니다")
        List<Long> suggestionIds,

    /* 승인 메모 (공통 적용) */
    @Size(max = 500, message = "승인 메모는 500자를 초과할 수 없습니다") String approvalNotes) {}
