package me.daejeong.andromeda.api.controller.inbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inbound.CompleteInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptResponse;
import me.daejeong.andromeda.api.dto.search.InboundReceiptSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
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

  // private final InboundReceiptService inboundReceiptService;

  /** 입고 목록 조회 */
  @GetMapping
  public ApiResponse<List<InboundReceiptResponse>> getInboundReceipts(
      @ModelAttribute InboundReceiptSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }

  /** 입고 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<InboundReceiptResponse> getInboundReceipt(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }

  /** 입고 생성 */
  @PostMapping
  public ApiResponse<InboundReceiptResponse> createInboundReceipt(
      @RequestBody @Valid CreateInboundReceiptRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }

  /** 입고 수정 (PENDING 상태만) */
  @PatchMapping("/{id}")
  public ApiResponse<InboundReceiptResponse> updateInboundReceipt(
      @PathVariable Long id,
      @RequestBody @Valid UpdateInboundReceiptRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }

  /** 입고 삭제 (PENDING 상태만) */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteInboundReceipt(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }

  /** 입고 검수 (액션) - LOT 생성 */
  @PostMapping("/{id}/inspect")
  public ApiResponse<InboundReceiptResponse> inspectInboundReceipt(
      @PathVariable Long id,
      @RequestBody @Valid InspectInboundReceiptRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }

  /** 입고 확정 (액션) - 재고 반영 */
  @PostMapping("/{id}/complete")
  public ApiResponse<InboundReceiptResponse> completeInboundReceipt(
      @PathVariable Long id,
      @RequestBody @Valid CompleteInboundReceiptRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptService 구현 필요");
  }
}
