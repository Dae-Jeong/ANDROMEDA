package me.daejeong.andromeda.api.dto.request.inbound;

import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 수정 요청 DTO (부분 수정)
 *
 * <p>제약: PENDING 상태에서만 수정 가능
 */
@Builder
public record UpdateInboundReceiptRequest(
    /* 입고일 */
    LocalDate receivedDate,

    /* 비고 */
    @Size(max = 1000, message = "비고는 1000자를 초과할 수 없습니다") String notes) {}
