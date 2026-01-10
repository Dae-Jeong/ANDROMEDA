package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Builder;

/**
 * 패킹 완료 요청 DTO
 *
 * <p>흐름: IN_PROGRESS → COMPLETED
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>패킹 박스 수, 총 중량 등 포장 정보 기록
 *   <li>완료 후 출고(OutboundShipment) 생성 가능
 * </ul>
 */
@Builder
public record CompletePackingTaskRequest(
    /* 포장 박스 수 */
    @Positive(message = "박스 수는 양수여야 합니다") Integer boxCount,

    /* 총 중량 (kg) */
    @Positive(message = "총 중량은 양수여야 합니다") BigDecimal totalWeight,

    /* 완료 메모 */
    @Size(max = 500, message = "완료 메모는 500자를 초과할 수 없습니다") String completionNotes) {}
