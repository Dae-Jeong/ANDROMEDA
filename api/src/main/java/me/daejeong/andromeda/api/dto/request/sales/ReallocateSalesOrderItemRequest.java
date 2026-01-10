package me.daejeong.andromeda.api.dto.request.sales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

/**
 * LOT 재할당 요청 DTO
 *
 * <p>사용 시점: 재고 실사 후 기존 할당 LOT에 불일치 발견 시
 *
 * <p>처리 내용:
 *
 * <ul>
 *   <li>기존 할당 해제 (reservedQuantity 원복)
 *   <li>FIFO 순서로 재할당
 *   <li>새로운 SalesOrderAllocation 생성
 * </ul>
 */
@Builder
public record ReallocateSalesOrderItemRequest(
    /* 재할당 사유 (필수) */
    @NotBlank(message = "재할당 사유는 필수입니다") @Size(max = 500, message = "재할당 사유는 500자를 초과할 수 없습니다")
        String reason) {}
