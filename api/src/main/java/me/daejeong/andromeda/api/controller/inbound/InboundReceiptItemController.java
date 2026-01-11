package me.daejeong.andromeda.api.controller.inbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 입고 품목 관리 API
 *
 * <p>입고별 품목 CRUD, 품목별 검수 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/inbound-receipts/{receiptId}/items")
@RequiredArgsConstructor
public class InboundReceiptItemController {

  // private final InboundReceiptItemService inboundReceiptItemService;

  /** 입고 품목 목록 조회 */
  @GetMapping
  public ApiResponse<List<InboundReceiptItemResponse>> getInboundReceiptItems(
      @PathVariable Long receiptId, @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptItemService 구현 필요");
  }

  /** 입고 품목 추가 */
  @PostMapping
  public ApiResponse<InboundReceiptItemResponse> addInboundReceiptItem(
      @PathVariable Long receiptId,
      @RequestBody @Valid CreateInboundReceiptItemRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptItemService 구현 필요");
  }

  /** 입고 품목 수정 */
  @PatchMapping("/{itemId}")
  public ApiResponse<InboundReceiptItemResponse> updateInboundReceiptItem(
      @PathVariable Long receiptId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdateInboundReceiptItemRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptItemService 구현 필요");
  }

  /** 입고 품목 삭제 */
  @DeleteMapping("/{itemId}")
  public ApiResponse<Void> deleteInboundReceiptItem(
      @PathVariable Long receiptId, @PathVariable Long itemId, @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptItemService 구현 필요");
  }

  /** 입고 품목별 검수 (액션) */
  @PostMapping("/{itemId}/inspect")
  public ApiResponse<InboundReceiptItemResponse> inspectInboundReceiptItem(
      @PathVariable Long receiptId,
      @PathVariable Long itemId,
      @RequestBody @Valid InspectInboundReceiptItemRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InboundReceiptItemService 구현 필요");
  }
}
