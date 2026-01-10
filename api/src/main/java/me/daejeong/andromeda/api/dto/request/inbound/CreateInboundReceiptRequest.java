package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 입고 등록 요청 DTO
 *
 * <p>흐름: 입고 등록 (PENDING) → 검수 (INSPECTED) → 완료 (COMPLETED)
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>purchaseOrderId: 발주서 연결 (선택), 무발주 입고도 가능
 *   <li>receivedDate: 실제 물품 도착일, 발주 리드타임 분석에 활용
 *   <li>items: 입고 품목, 발주 품목과 1:1 또는 분할 입고 가능
 * </ul>
 */
@Builder
public record CreateInboundReceiptRequest(
    /* 발주서 ID (선택, 무발주 입고 시 null) */
    Long purchaseOrderId,

    /* 공급사 ID (발주서 없는 경우 필수) */
    Long supplierId,

    /* 입고일 */
    LocalDate receivedDate,

    /* 입고 품목 목록 */
    @NotEmpty(message = "최소 1개 이상의 품목이 필요합니다") @Valid List<CreateInboundReceiptItemRequest> items,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
