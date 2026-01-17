package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 바코드 수정 커맨드
 *
 * @param barcodeType 바코드 타입
 * @param isPrimary 주 바코드 여부
 * @param description 설명
 * @param active 활성 여부
 */
@Builder
public record UpdateBarcodeCommand(
    String barcodeType, Boolean isPrimary, String description, Boolean active) {}
