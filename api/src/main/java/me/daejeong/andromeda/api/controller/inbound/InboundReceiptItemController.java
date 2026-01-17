package me.daejeong.andromeda.api.controller.inbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inbound.InboundReceiptItemDocs;
import me.daejeong.andromeda.api.dto.request.inbound.CreateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.InspectInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.request.inbound.UpdateInboundReceiptItemRequest;
import me.daejeong.andromeda.api.dto.response.inbound.InboundReceiptItemResponse;
import me.daejeong.andromeda.api.mapper.inbound.InboundMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptItemService;
import org.springframework.http.ResponseEntity;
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

  private final InboundReceiptItemService inboundReceiptItemService;
  private final InboundMapper inboundMapper;

  /** 입고 품목 목록 조회 */
  @ApiDocs(InboundReceiptItemDocs.GetInboundReceiptItems.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<InboundReceiptItemResponse>>> getInboundReceiptItems(
      @PathVariable Long receiptId, @Context RequestContext context) {
    var serviceContext = inboundMapper.toServiceContext(context);
    var result = inboundReceiptItemService.getInboundReceiptItems(receiptId, serviceContext);
    return ApiResponse.ok(inboundMapper.toInboundReceiptItemResponseList(result));
  }

  /** 입고 품목 추가 */
  @ApiDocs(InboundReceiptItemDocs.AddInboundReceiptItem.class)
  @PostMapping
  public ResponseEntity<ApiBody<InboundReceiptItemResponse>> addInboundReceiptItem(
      @PathVariable Long receiptId,
      @RequestBody @Valid CreateInboundReceiptItemRequest request,
      @Context RequestContext context) {
    var command = inboundMapper.toCommand(request);
    var serviceContext = inboundMapper.toServiceContext(context);
    var result =
        inboundReceiptItemService.addInboundReceiptItem(receiptId, command, serviceContext);
    return ApiResponse.created(inboundMapper.toResponse(result));
  }

  /** 입고 품목 수정 */
  @ApiDocs(InboundReceiptItemDocs.UpdateInboundReceiptItem.class)
  @PatchMapping("/{itemId}")
  public ResponseEntity<ApiBody<InboundReceiptItemResponse>> updateInboundReceiptItem(
      @PathVariable Long receiptId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdateInboundReceiptItemRequest request,
      @Context RequestContext context) {
    var command = inboundMapper.toCommand(request);
    var serviceContext = inboundMapper.toServiceContext(context);
    var result =
        inboundReceiptItemService.updateInboundReceiptItem(
            receiptId, itemId, command, serviceContext);
    return ApiResponse.ok(inboundMapper.toResponse(result));
  }

  /** 입고 품목 삭제 */
  @ApiDocs(InboundReceiptItemDocs.DeleteInboundReceiptItem.class)
  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> deleteInboundReceiptItem(
      @PathVariable Long receiptId, @PathVariable Long itemId, @Context RequestContext context) {
    var serviceContext = inboundMapper.toServiceContext(context);
    inboundReceiptItemService.deleteInboundReceiptItem(receiptId, itemId, serviceContext);
    return ApiResponse.noContent();
  }

  /** 입고 품목별 검수 (액션) */
  @ApiDocs(InboundReceiptItemDocs.InspectInboundReceiptItem.class)
  @PostMapping("/{itemId}/inspect")
  public ResponseEntity<ApiBody<InboundReceiptItemResponse>> inspectInboundReceiptItem(
      @PathVariable Long receiptId,
      @PathVariable Long itemId,
      @RequestBody @Valid InspectInboundReceiptItemRequest request,
      @Context RequestContext context) {
    var command = inboundMapper.toCommand(request);
    var serviceContext = inboundMapper.toServiceContext(context);
    var result =
        inboundReceiptItemService.inspectInboundReceiptItem(
            receiptId, itemId, command, serviceContext);
    return ApiResponse.ok(inboundMapper.toResponse(result));
  }
}
