package me.daejeong.andromeda.api.service.inbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.inbound.CompleteInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.search.InboundReceiptSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 입고 접수 서비스 */
public interface InboundReceiptService {

  /** 입고 접수 목록 조회 */
  List<InboundReceiptResponse> getInboundReceipts(
      InboundReceiptSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 입고 접수 상세 조회 */
  InboundReceiptResponse getInboundReceipt(Long id, RequestContext context);

  /** 입고 접수 생성 */
  InboundReceiptResponse createInboundReceipt(
      CreateInboundReceiptRequest request, RequestContext context);

  /** 입고 접수 수정 */
  InboundReceiptResponse updateInboundReceipt(
      Long id, UpdateInboundReceiptRequest request, RequestContext context);

  /** 입고 접수 삭제 */
  void deleteInboundReceipt(Long id, RequestContext context);

  /** 입고 검수 */
  InboundReceiptResponse inspectInboundReceipt(
      Long id, InspectInboundReceiptRequest request, RequestContext context);

  /** 입고 완료 */
  InboundReceiptResponse completeInboundReceipt(
      Long id, CompleteInboundReceiptRequest request, RequestContext context);

  /** 검수 대기 입고 목록 조회 (PENDING 상태) */
  List<InboundReceiptResponse> getPendingInspection(CursorPageRequest page, RequestContext context);
}
