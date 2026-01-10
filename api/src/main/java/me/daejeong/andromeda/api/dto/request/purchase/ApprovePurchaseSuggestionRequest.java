package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 발주 제안 승인 요청 DTO
 *
 * <p>흐름: 발주 제안 승인 → PurchaseOrder 자동 생성 (PENDING)
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>배치에서 생성된 발주 제안을 승인하여 실제 발주서로 전환
 *   <li>승인 시 supplierId, 품목, 수량이 그대로 발주서에 복사됨
 *   <li>발주서 생성 후 추가 수정이 필요하면 발주서 수정 API 사용
 * </ul>
 */
@Builder
public record ApprovePurchaseSuggestionRequest(
    /* 승인 메모 */
    @Size(max = 500, message = "승인 메모는 500자를 초과할 수 없습니다") String approvalNotes) {}
