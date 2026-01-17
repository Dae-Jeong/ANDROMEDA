package me.daejeong.andromeda.common.dto.inventory;

import java.time.LocalDate;
import lombok.Builder;

/**
 * LOT 생성 커맨드
 *
 * @param productId 제품 ID
 * @param lotNumber LOT 번호
 * @param manufactureDate 제조일
 * @param expirationDate 유통기한
 * @param supplierId 공급사 ID
 * @param notes 메모
 */
@Builder
public record CreateLotCommand(
    Long productId,
    String lotNumber,
    LocalDate manufactureDate,
    LocalDate expirationDate,
    Long supplierId,
    String notes) {}
