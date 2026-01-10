package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 발주서 생성 요청 DTO
 *
 * <p>흐름: 발주서 생성 (PENDING) → 승인 (APPROVED) → 입고 → 완료
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>supplierId: 공급사별 발주 관리, 공급사-제품 매핑 확인 필요
 *   <li>expectedDeliveryDate: 입고 예정일, 배치에서 입고 지연 모니터링에 활용
 *   <li>items: 최소 1개 품목 필수, 품목 없는 발주서 생성 방지
 * </ul>
 */
@Builder
public record CreatePurchaseOrderRequest(
    /* 공급사 ID */
    @NotNull(message = "공급사 ID는 필수입니다") Long supplierId,

    /* 예상 배송일 */
    LocalDate expectedDeliveryDate,

    /* 발주 품목 목록 */
    @NotEmpty(message = "최소 1개 이상의 품목이 필요합니다") @Valid List<CreatePurchaseOrderItemRequest> items,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
