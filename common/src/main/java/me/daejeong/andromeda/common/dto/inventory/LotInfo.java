package me.daejeong.andromeda.common.dto.inventory;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

/**
 * LOT 정보
 *
 * @param id LOT ID
 * @param productId 제품 ID
 * @param productCode 제품 코드
 * @param productName 제품 이름
 * @param lotNumber LOT 번호
 * @param manufactureDate 제조일
 * @param expirationDate 유통기한
 * @param supplierId 공급사 ID
 * @param supplierName 공급사 이름
 * @param notes 메모
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record LotInfo(
    Long id,
    Long productId,
    String productCode,
    String productName,
    String lotNumber,
    LocalDate manufactureDate,
    LocalDate expirationDate,
    Long supplierId,
    String supplierName,
    String notes,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
