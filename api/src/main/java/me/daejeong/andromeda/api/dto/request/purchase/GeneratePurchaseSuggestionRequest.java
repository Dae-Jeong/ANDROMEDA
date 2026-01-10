package me.daejeong.andromeda.api.dto.request.purchase;

import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

/**
 * 발주 제안 생성 요청 DTO
 *
 * <p>사용: POST /purchase-suggestions/generate
 *
 * <p>설계 근거:
 *
 * <ul>
 *   <li>배치 스케줄러가 아닌 수동 트리거 시 사용
 *   <li>특정 제품/로케이션만 대상으로 제안 생성 가능
 *   <li>전체 조건 미지정 시 모든 재주문점 이하 품목 대상
 * </ul>
 */
@Builder
public record GeneratePurchaseSuggestionRequest(
    /* 대상 제품 ID 목록 (미지정 시 전체) */
    List<Long> productIds,

    /* 대상 로케이션 ID 목록 (미지정 시 전체) */
    List<Long> locationIds,

    /* 대상 공급사 ID 목록 (미지정 시 전체) */
    List<Long> supplierIds,

    /* 카테고리 ID 목록 (미지정 시 전체) */
    List<Long> categoryIds,

    /* 강제 생성 여부 (재주문점 이상이어도 생성) */
    Boolean forceGenerate,

    /* 생성 사유 */
    @Size(max = 500, message = "생성 사유는 500자를 초과할 수 없습니다") String reason) {}
