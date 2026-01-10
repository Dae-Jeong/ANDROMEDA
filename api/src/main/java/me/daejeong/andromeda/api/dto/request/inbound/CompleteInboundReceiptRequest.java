package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * 입고 완료 요청 DTO
 *
 * <p>흐름: INSPECTED → COMPLETED
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>입고 최종 확인
 *   <li>연결된 발주서 상태 업데이트 (APPROVED → RECEIVED 또는 PARTIAL)
 *   <li>분할 입고인 경우 발주 품목별 입고 수량 합산 확인
 * </ul>
 */
@Builder
public record CompleteInboundReceiptRequest(
    /* 완료 메모 */
    @Size(max = 1000, message = "완료 메모는 1000자를 초과할 수 없습니다") String completionNotes) {}
