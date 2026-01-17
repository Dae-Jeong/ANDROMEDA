package me.daejeong.andromeda.common.dto.inbound;

import lombok.Builder;

/**
 * 입고 완료 커맨드
 *
 * @param completionNotes 완료 메모
 */
@Builder
public record CompleteInboundReceiptCommand(String completionNotes) {}
