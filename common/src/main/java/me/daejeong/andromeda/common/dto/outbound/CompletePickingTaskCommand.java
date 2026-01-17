package me.daejeong.andromeda.common.dto.outbound;

import java.util.List;
import lombok.Builder;

/**
 * 피킹 완료 커맨드
 *
 * @param pickedItems 피킹 완료 품목 목록
 * @param completionNotes 완료 메모
 */
@Builder
public record CompletePickingTaskCommand(
    List<PickingItemConfirmCommand> pickedItems, String completionNotes) {}
