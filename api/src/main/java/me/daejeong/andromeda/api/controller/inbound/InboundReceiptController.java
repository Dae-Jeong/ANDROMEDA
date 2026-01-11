package me.daejeong.andromeda.api.controller.inbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inbound.InboundReceiptDocs;
import me.daejeong.andromeda.api.dto.request.inbound.CompleteInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.search.InboundReceiptSearchCriteria;
import me.daejeong.andromeda.api.service.inbound.InboundReceiptService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 입고 관리 API
 *
 * <p>입고 CRUD, 검수, 확정 워크플로우 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/inbound-receipts")
@RequiredArgsConstructor
public class InboundReceiptController {

  private final InboundReceiptService inboundReceiptService;

  /** 입고 목록 조회 */
  @ApiDocs(InboundReceiptDocs.GetInboundReceipts.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<InboundReceiptResponse>>> getInboundReceipts(
      @ModelAttribute InboundReceiptSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(inboundReceiptService.getInboundReceipts(criteria, page, context));
  }

  /** 입고 상세 조회 */
  @ApiDocs(InboundReceiptDocs.GetInboundReceipt.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<InboundReceiptResponse>> getInboundReceipt(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(inboundReceiptService.getInboundReceipt(id, context));
  }

  /** 입고 생성 */
  @ApiDocs(InboundReceiptDocs.CreateInboundReceipt.class)
  @PostMapping
  public ResponseEntity<ApiBody<InboundReceiptResponse>> createInboundReceipt(
      @RequestBody @Valid CreateInboundReceiptRequest request, @Context RequestContext context) {
    return ApiResponse.created(inboundReceiptService.createInboundReceipt(request, context));
  }

  /** 입고 수정 (PENDING 상태만) */
  @ApiDocs(InboundReceiptDocs.UpdateInboundReceipt.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<InboundReceiptResponse>> updateInboundReceipt(
      @PathVariable Long id,
      @RequestBody @Valid UpdateInboundReceiptRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(inboundReceiptService.updateInboundReceipt(id, request, context));
  }

  /** 입고 삭제 (PENDING 상태만) */
  @ApiDocs(InboundReceiptDocs.DeleteInboundReceipt.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteInboundReceipt(
      @PathVariable Long id, @Context RequestContext context) {
    inboundReceiptService.deleteInboundReceipt(id, context);
    return ApiResponse.noContent();
  }

  /** 입고 검수 (액션) - LOT 생성 */
  @ApiDocs(InboundReceiptDocs.InspectInboundReceipt.class)
  @PostMapping("/{id}/inspect")
  public ResponseEntity<ApiBody<InboundReceiptResponse>> inspectInboundReceipt(
      @PathVariable Long id,
      @RequestBody @Valid InspectInboundReceiptRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(inboundReceiptService.inspectInboundReceipt(id, request, context));
  }

  /** 입고 확정 (액션) - 재고 반영 */
  @ApiDocs(InboundReceiptDocs.CompleteInboundReceipt.class)
  @PostMapping("/{id}/complete")
  public ResponseEntity<ApiBody<InboundReceiptResponse>> completeInboundReceipt(
      @PathVariable Long id,
      @RequestBody @Valid CompleteInboundReceiptRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(inboundReceiptService.completeInboundReceipt(id, request, context));
  }

  /** 검수 대기 입고 목록 조회 (PENDING 상태) */
  @ApiDocs(InboundReceiptDocs.GetPendingInspection.class)
  @GetMapping("/pending-inspection")
  public ResponseEntity<ApiBody<List<InboundReceiptResponse>>> getPendingInspection(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    return ApiResponse.ok(inboundReceiptService.getPendingInspection(page, context));
  }
}
