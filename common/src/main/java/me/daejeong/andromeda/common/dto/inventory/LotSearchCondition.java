package me.daejeong.andromeda.common.dto.inventory;

import java.time.LocalDate;
import lombok.Builder;

/**
 * LOT 검색 조건
 *
 * @param productId 제품 ID
 * @param lotNumber LOT 번호 (LIKE 검색)
 * @param supplierId 공급사 ID
 * @param manufactureDateFrom 제조일 시작
 * @param manufactureDateTo 제조일 종료
 * @param expiringWithin 유통기한 만료 임박 (일 수)
 * @param active 활성 여부
 */
@Builder
public record LotSearchCondition(
    Long productId,
    String lotNumber,
    Long supplierId,
    LocalDate manufactureDateFrom,
    LocalDate manufactureDateTo,
    Integer expiringWithin,
    Boolean active) {}
