package me.daejeong.andromeda.common.dto.purchase;

import java.time.LocalDate;
import lombok.Builder;

/**
 * 발주서 수정 커맨드
 *
 * @param supplierId 공급사 ID
 * @param expectedDeliveryDate 예상 배송일
 * @param notes 비고
 */
@Builder
public record UpdatePurchaseOrderCommand(
    Long supplierId, LocalDate expectedDeliveryDate, String notes) {}
