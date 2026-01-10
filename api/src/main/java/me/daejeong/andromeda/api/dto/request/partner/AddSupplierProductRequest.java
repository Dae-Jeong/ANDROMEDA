package me.daejeong.andromeda.api.dto.request.partner;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

/* 공급 제품 매핑 요청 DTO */
@Builder
public record AddSupplierProductRequest(
    /* 제품 ID */
    @NotNull(message = "제품 ID는 필수입니다") Long productId) {}
