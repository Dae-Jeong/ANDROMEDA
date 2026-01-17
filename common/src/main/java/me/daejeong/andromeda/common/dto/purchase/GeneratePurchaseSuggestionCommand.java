package me.daejeong.andromeda.common.dto.purchase;

import java.util.List;
import lombok.Builder;

/**
 * 발주 제안 생성 커맨드
 *
 * @param productIds 대상 제품 ID 목록 (미지정 시 전체)
 * @param locationIds 대상 로케이션 ID 목록 (미지정 시 전체)
 * @param supplierIds 대상 공급사 ID 목록 (미지정 시 전체)
 * @param categoryIds 카테고리 ID 목록 (미지정 시 전체)
 * @param forceGenerate 강제 생성 여부 (재주문점 이상이어도 생성)
 * @param reason 생성 사유
 */
@Builder
public record GeneratePurchaseSuggestionCommand(
    List<Long> productIds,
    List<Long> locationIds,
    List<Long> supplierIds,
    List<Long> categoryIds,
    Boolean forceGenerate,
    String reason) {}
