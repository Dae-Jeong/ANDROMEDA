package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 입고 품목 수정 요청 DTO (부분 수정, 검수 정보 입력)
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>검수 시 acceptedQuantity(양품), rejectedQuantity(불량) 입력
 *   <li>LOT 정보: 검수 완료 시 LOT 생성에 사용
 *   <li>locationId: 입고될 로케이션 지정
 * </ul>
 */
@Builder
public record UpdateInboundReceiptItemRequest(
    /* 수령 수량 */
    @Positive(message = "수령 수량은 양수여야 합니다") BigDecimal receivedQuantity,

    /* 사용 단위 코드 */
    @Size(max = 20, message = "단위 코드는 20자를 초과할 수 없습니다") String unit,

    /* 비고 */
    @Size(max = 500, message = "비고는 500자를 초과할 수 없습니다") String notes) {}
