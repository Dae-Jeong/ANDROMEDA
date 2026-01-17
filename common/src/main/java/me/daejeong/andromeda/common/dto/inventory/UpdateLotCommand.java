package me.daejeong.andromeda.common.dto.inventory;

import java.time.LocalDate;
import lombok.Builder;

/**
 * LOT 수정 커맨드
 *
 * @param expirationDate 유통기한
 * @param notes 메모
 * @param active 활성 여부
 */
@Builder
public record UpdateLotCommand(LocalDate expirationDate, String notes, Boolean active) {}
