package me.daejeong.andromeda.api.dto.request.sales;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 판매 주문 품목 생성 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>unit: 고객 요청 단위 (BOX, EA 등)
 *   <li>quantity: 주문 수량
 *   <li>unitPrice: 판매 단가 (고객별 가격 정책 적용)
 *   <li>확정 시 unit_snapshot, conversion_rate_snapshot 저장
 * </ul>
 */
@Builder
public record CreateSalesOrderItemRequest(
    /* 제품 ID */
    @NotNull(message = "제품 ID는 필수입니다") Long productId,

    /* 주문 수량 */
    @NotNull(message = "주문 수량은 필수입니다") @Positive(message = "주문 수량은 양수여야 합니다") BigDecimal quantity,

    /* 사용 단위 코드 */
    @NotBlank(message = "단위는 필수입니다") @Size(max = 20, message = "단위 코드는 20자를 초과할 수 없습니다")
        String unit,

    /* 단위당 가격 */
    @Positive(message = "단가는 양수여야 합니다") BigDecimal unitPrice,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
