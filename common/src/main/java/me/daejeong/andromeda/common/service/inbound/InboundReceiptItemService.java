package me.daejeong.andromeda.common.service.inbound;

import java.util.List;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 입고 접수 항목 서비스 */
public interface InboundReceiptItemService {

  /** 입고 접수 항목 목록 조회 */
  List<InboundReceiptItemInfo> getInboundReceiptItems(Long receiptId, ServiceContext context);

  /** 입고 접수 항목 추가 */
  InboundReceiptItemInfo addInboundReceiptItem(
      Long receiptId, CreateInboundReceiptItemCommand command, ServiceContext context);

  /** 입고 접수 항목 수정 */
  InboundReceiptItemInfo updateInboundReceiptItem(
      Long receiptId, Long itemId, UpdateInboundReceiptItemCommand command, ServiceContext context);

  /** 입고 접수 항목 삭제 */
  void deleteInboundReceiptItem(Long receiptId, Long itemId, ServiceContext context);

  /** 입고 항목 검수 */
  InboundReceiptItemInfo inspectInboundReceiptItem(
      Long receiptId,
      Long itemId,
      InspectInboundReceiptItemCommand command,
      ServiceContext context);
}
