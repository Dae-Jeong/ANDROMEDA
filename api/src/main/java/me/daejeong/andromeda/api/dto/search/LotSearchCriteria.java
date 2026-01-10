package me.daejeong.andromeda.api.dto.search;

import java.time.LocalDate;
import lombok.Builder;

/**
 * LOT 검색 조건 DTO
 *
 * <p>사용: GET /api/v1/lots?productId=1&supplierId=2&expiringWithin=30
 */
@Builder
public record LotSearchCriteria(
    /* 제품 ID */
    Long productId,

    /* LOT 번호 (LIKE 검색) */
    String lotNumber,

    /* 공급사 ID */
    Long supplierId,

    /* 제조일 시작 */
    LocalDate manufactureDateFrom,

    /* 제조일 종료 */
    LocalDate manufactureDateTo,

    /* 유통기한 만료 임박 (일 수) */
    Integer expiringWithin,

    /* 활성 여부 */
    Boolean active) {}
