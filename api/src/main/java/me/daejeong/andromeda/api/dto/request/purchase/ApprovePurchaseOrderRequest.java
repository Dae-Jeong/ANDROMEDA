package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 발주서 승인 요청 DTO
 *
 * <p>흐름: PENDING → APPROVED
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>승인 시 공급사에 발주 전송 (이메일, 팩스, EDI 등)
 *   <li>승인 이후 발주서 수정 불가
 *   <li>입고 대기 상태로 전환, 입고 등록 가능
 * </ul>
 */
@Builder
public record ApprovePurchaseOrderRequest(
    /* 승인 메모 */
    @Size(max = 500, message = "승인 메모는 500자를 초과할 수 없습니다") String approvalNotes) {}
