package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 발주 품목 생성 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>unit: 사용 단위 코드 (BOX, EA 등), product_unit에서 conversion_rate 조회
 *   <li>quantity: 발주 수량, 서버에서 base_quantity = quantity × conversion_rate 계산
 *   <li>unitPrice: 단위당 가격, 발주 총액 계산 및 원가 관리에 활용
 * </ul>
 */
@Builder
public record CreatePurchaseOrderItemRequest(
    /* 제품 ID */
    @NotNull(message = "제품 ID는 필수입니다") Long productId,

    /* 발주 수량 */
    @NotNull(message = "발주 수량은 필수입니다") @Positive(message = "발주 수량은 양수여야 합니다") BigDecimal quantity,

    /* 사용 단위 코드 (BOX, EA 등) */
    @NotBlank(message = "단위는 필수입니다") @Size(max = 20, message = "단위 코드는 20자를 초과할 수 없습니다")
        String unit,

    /* 단위당 가격 */
    @Positive(message = "단가는 양수여야 합니다") BigDecimal unitPrice,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
