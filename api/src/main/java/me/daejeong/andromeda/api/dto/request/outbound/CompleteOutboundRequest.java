package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 출고 완료 (배송 완료) 요청 DTO
 *
 * <p>흐름: SHIPPED → DELIVERED
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>배송 완료 확인
 *   <li>판매 주문 상태 완료 처리
 *   <li>매출 인식 (수익 인식 보고서에 반영)
 * </ul>
 */
@Builder
public record CompleteOutboundRequest(
    /* 배송 완료 시각 */
    LocalDateTime deliveredAt,

    /* 수령인 */
    @Size(max = 100, message = "수령인은 100자를 초과할 수 없습니다") String receivedBy,

    /* 완료 메모 */
    @Size(max = 500, message = "완료 메모는 500자를 초과할 수 없습니다") String completionNotes) {}
