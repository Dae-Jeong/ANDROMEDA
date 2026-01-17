package me.daejeong.andromeda.common.dto.inbound;

import java.time.LocalDate;
import java.util.List;
import lombok.Builder;

/**
 * 입고 접수 생성 커맨드
 *
 * @param purchaseOrderId 발주서 ID (선택, 무발주 입고 시 null)
 * @param supplierId 공급사 ID (발주서 없는 경우 필수)
 * @param receivedDate 입고일
 * @param items 입고 품목 목록
 * @param notes 비고
 */
@Builder
public record CreateInboundReceiptCommand(
    Long purchaseOrderId,
    Long supplierId,
    LocalDate receivedDate,
    List<CreateInboundReceiptItemCommand> items,
    String notes) {}
