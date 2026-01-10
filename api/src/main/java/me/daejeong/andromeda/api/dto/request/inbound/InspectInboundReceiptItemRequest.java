package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 품목 검수 요청 DTO
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>acceptedQuantity + rejectedQuantity = receivedQuantity 검증 필요
 *   <li>manufactureDate: LOT 생성 시 FIFO 정렬 기준
 *   <li>expirationDate: 유통기한 관리, 알림 트리거
 *   <li>locationId: 입고 위치, 기본값은 RECEIVING 로케이션
 * </ul>
 *
 * <p>처리: acceptedQuantity > 0 인 경우 LOT 생성 + 재고 증가
 */
@Builder
public record InspectInboundReceiptItemRequest(
    /* 입고 품목 ID */
    @NotNull(message = "입고 품목 ID는 필수입니다") Long inboundReceiptItemId,

    /* 양품 수량 */
    @NotNull(message = "양품 수량은 필수입니다") @PositiveOrZero(message = "양품 수량은 0 이상이어야 합니다")
        BigDecimal acceptedQuantity,

    /* 불량 수량 */
    @NotNull(message = "불량 수량은 필수입니다") @PositiveOrZero(message = "불량 수량은 0 이상이어야 합니다")
        BigDecimal rejectedQuantity,

    /* 제조일 (LOT 생성용, FIFO 정렬 기준) */
    @NotNull(message = "제조일은 필수입니다") LocalDate manufactureDate,

    /* 유통기한 (선택) */
    LocalDate expirationDate,

    /* LOT 번호 (선택, 미입력 시 자동 생성) */
    @Size(max = 100, message = "LOT 번호는 100자를 초과할 수 없습니다") String lotNumber,

    /* 입고 로케이션 ID */
    @NotNull(message = "로케이션 ID는 필수입니다") Long locationId,

    /* 검수 메모 */
    @Size(max = 500, message = "검수 메모는 500자를 초과할 수 없습니다") String notes) {}
