package me.daejeong.andromeda.common.dto.partner;

import lombok.Builder;

/**
 * 공급 제품 매핑 커맨드
 *
 * @param productId 제품 ID
 */
@Builder
public record AddSupplierProductCommand(Long productId) {}
