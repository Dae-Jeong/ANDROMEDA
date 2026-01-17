package me.daejeong.andromeda.common.dto.inbound;

import java.util.List;
import lombok.Builder;

/**
 * 입고 검수 커맨드
 *
 * @param items 검수 품목 목록
 * @param inspectionNotes 검수 메모
 */
@Builder
public record InspectInboundReceiptCommand(
    List<InspectInboundReceiptItemCommand> items, String inspectionNotes) {}
