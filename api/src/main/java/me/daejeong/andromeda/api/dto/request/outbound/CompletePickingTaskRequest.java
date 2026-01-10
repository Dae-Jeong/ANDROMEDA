package me.daejeong.andromeda.api.dto.request.outbound;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

/**
 * 피킹 완료 요청 DTO
 *
 * <p>흐름: IN_PROGRESS → COMPLETED
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>실제 피킹한 LOT별 수량 확인
 *   <li>할당 수량과 실제 피킹 수량 불일치 시 조정 필요
 *   <li>완료 후 패킹 작업 시작 가능
 * </ul>
 */
@Builder
public record CompletePickingTaskRequest(
    /* 피킹 완료 품목 목록 */
    @NotEmpty(message = "최소 1개 이상의 피킹 항목이 필요합니다") @Valid
        List<PickingItemConfirmRequest> pickedItems,

    /* 완료 메모 */
    @Size(max = 500, message = "완료 메모는 500자를 초과할 수 없습니다") String completionNotes) {}
