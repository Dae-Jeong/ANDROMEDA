package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

/**
 * 출고 등록 요청 DTO
 *
 * <p>흐름: 패킹 완료 → 출고 등록 → 출고 처리 (ship) → 배송 완료
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>salesOrderId: 출고할 판매 주문
 *   <li>패킹 완료된 물품을 출고 문서로 등록
 *   <li>배송 정보 입력 (운송사, 송장번호 등)
 * </ul>
 */
@Builder
public record CreateOutboundShipmentRequest(
    /* 판매 주문 ID */
    @NotNull(message = "판매 주문 ID는 필수입니다") Long salesOrderId,

    /* 운송사 */
    @Size(max = 100, message = "운송사는 100자를 초과할 수 없습니다") String carrier,

    /* 배송 주소 (주문과 다른 경우) */
    @Size(max = 500, message = "배송 주소는 500자를 초과할 수 없습니다") String deliveryAddress,

    /* 출고 품목 목록 */
    @NotEmpty(message = "최소 1개 이상의 품목이 필요합니다") @Valid List<CreateOutboundShipmentItemRequest> items,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
