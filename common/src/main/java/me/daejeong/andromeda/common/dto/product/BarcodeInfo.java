package me.daejeong.andromeda.common.dto.product;

import java.time.LocalDateTime;
import lombok.Builder;

/**
 * 바코드 정보
 *
 * @param id 바코드 ID
 * @param productId 제품 ID
 * @param barcode 바코드 값
 * @param barcodeType 바코드 타입
 * @param isPrimary 주 바코드 여부
 * @param description 바코드 설명
 * @param active 활성 여부
 * @param createdAt 생성일시
 * @param createdBy 생성자 ID
 * @param updatedAt 수정일시
 * @param updatedBy 수정자 ID
 */
@Builder
public record BarcodeInfo(
    Long id,
    Long productId,
    String barcode,
    String barcodeType,
    Boolean isPrimary,
    String description,
    Boolean active,
    LocalDateTime createdAt,
    Long createdBy,
    LocalDateTime updatedAt,
    Long updatedBy) {}
