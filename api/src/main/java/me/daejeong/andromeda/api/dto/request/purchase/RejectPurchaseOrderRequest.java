package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 발주서 반려 요청 DTO
 *
 * <p>흐름: PENDING → REJECTED
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>반려 사유 필수 - 재작성 시 참고
 *   <li>반려된 발주서는 수정 후 재승인 요청 가능
 * </ul>
 */
@Builder
public record RejectPurchaseOrderRequest(
    /* 반려 사유 (필수) */
    @NotBlank(message = "반려 사유는 필수입니다") @Size(max = 1000, message = "반려 사유는 1000자를 초과할 수 없습니다")
        String rejectionReason) {}
