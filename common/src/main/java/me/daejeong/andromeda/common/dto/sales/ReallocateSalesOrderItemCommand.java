package me.daejeong.andromeda.common.dto.sales;

import lombok.Builder;

/**
 * LOT 재할당 커맨드
 *
 * @param reason 재할당 사유
 */
@Builder
public record ReallocateSalesOrderItemCommand(String reason) {}
