package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 발주 제안 거부 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>현재 재고 상황이 제안과 다를 경우 거부
 *   <li>다른 공급사 또는 다른 수량으로 수동 발주 진행
 * </ul>
 */
@Builder
public record RejectPurchaseSuggestionRequest(
    /* 거부 사유 (필수) */
    @NotBlank(message = "거부 사유는 필수입니다") @Size(max = 1000, message = "거부 사유는 1000자를 초과할 수 없습니다")
        String rejectionReason) {}
