package me.daejeong.andromeda.common.dto.inbound;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 입고 접수 수정 커맨드
 *
 * @param receivedDate 입고일
 * @param notes 비고
 */
@Builder
public record UpdateInboundReceiptCommand(LocalDate receivedDate, String notes) {}
