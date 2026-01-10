package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 피킹 품목 확인 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>LOT별로 실제 피킹한 수량 확인
 *   <li>피킹 수량이 할당 수량과 다를 경우 차이 기록
 *   <li>재고 불일치 발견 시 별도 조정 프로세스 진행
 * </ul>
 */
@Builder
public record PickingItemConfirmRequest(
    /* LOT ID */
    @NotNull(message = "LOT ID는 필수입니다") Long lotId,

    /* 로케이션 ID */
    @NotNull(message = "로케이션 ID는 필수입니다") Long locationId,

    /* 실제 피킹 수량 */
    @NotNull(message = "피킹 수량은 필수입니다") @PositiveOrZero(message = "피킹 수량은 0 이상이어야 합니다")
        BigDecimal pickedQuantity,

    /* 비고 (수량 차이 사유 등) */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
