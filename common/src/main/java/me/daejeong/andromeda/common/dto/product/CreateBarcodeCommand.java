package me.daejeong.andromeda.common.dto.product;

import lombok.Builder;

/**
 * 바코드 생성 커맨드
 *
 * @param barcode 바코드 값
 * @param barcodeType 바코드 타입
 * @param isPrimary 주 바코드 여부
 * @param description 설명
 */
@Builder
public record CreateBarcodeCommand(
    String barcode, String barcodeType, Boolean isPrimary, String description) {}
