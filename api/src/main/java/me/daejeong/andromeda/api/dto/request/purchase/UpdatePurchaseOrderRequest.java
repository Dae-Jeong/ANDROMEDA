package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 발주서 수정 요청 DTO (부분 수정)
 *
 * <p>제약: PENDING 상태에서만 수정 가능
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>APPROVED 이후에는 공급사에 이미 발주가 전달되었으므로 수정 불가
 *   <li>품목 수정은 별도 API (items/{itemId}) 사용
 * </ul>
 */
@Builder
public record UpdatePurchaseOrderRequest(
    /* 공급사 ID */
    Long supplierId,

    /* 예상 배송일 */
    LocalDate expectedDeliveryDate,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
