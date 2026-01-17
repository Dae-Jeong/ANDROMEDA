package me.daejeong.andromeda.common.dto.purchase;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 발주서 생성 커맨드
 *
 * @param supplierId 공급사 ID
 * @param expectedDeliveryDate 예상 배송일
 * @param items 발주 품목 목록
 * @param notes 비고
 */
@Builder
public record CreatePurchaseOrderCommand(
    Long supplierId,
    LocalDate expectedDeliveryDate,
    List<CreatePurchaseOrderItemCommand> items,
    String notes) {}
