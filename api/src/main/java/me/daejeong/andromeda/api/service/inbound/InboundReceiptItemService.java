package me.daejeong.andromeda.api.service.inbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 입고 접수 항목 서비스 */
public interface InboundReceiptItemService {

  /** 입고 접수 항목 목록 조회 */
  List<InboundReceiptItemResponse> getInboundReceiptItems(Long receiptId, RequestContext context);

  /** 입고 접수 항목 추가 */
  InboundReceiptItemResponse addInboundReceiptItem(
      Long receiptId, CreateInboundReceiptItemRequest request, RequestContext context);

  /** 입고 접수 항목 수정 */
  InboundReceiptItemResponse updateInboundReceiptItem(
      Long receiptId, Long itemId, UpdateInboundReceiptItemRequest request, RequestContext context);

  /** 입고 접수 항목 삭제 */
  void deleteInboundReceiptItem(Long receiptId, Long itemId, RequestContext context);

  /** 입고 항목 검수 */
  InboundReceiptItemResponse inspectInboundReceiptItem(
      Long receiptId,
      Long itemId,
      InspectInboundReceiptItemRequest request,
      RequestContext context);
}
