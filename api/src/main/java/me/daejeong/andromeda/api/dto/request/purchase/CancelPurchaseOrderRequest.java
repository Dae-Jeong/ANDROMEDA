package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 발주서 취소 요청 DTO
 *
 * <p>흐름: PENDING/APPROVED → CANCELLED
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>취소 사유 필수 - 감사 추적용
 *   <li>APPROVED 상태에서 취소 시 공급사 통보 필요 (별도 프로세스)
 *   <li>이미 입고가 시작된 경우 취소 불가
 * </ul>
 */
@Builder
public record CancelPurchaseOrderRequest(
    /* 취소 사유 (필수) */
    @NotBlank(message = "취소 사유는 필수입니다") @Size(max = 1000, message = "취소 사유는 1000자를 초과할 수 없습니다")
        String cancellationReason) {}
