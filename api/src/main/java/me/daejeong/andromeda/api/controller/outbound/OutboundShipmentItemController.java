package me.daejeong.andromeda.api.controller.outbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.request.outbound.UpdateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentItemResponse;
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
 * 출고 배송 품목 관리 API
 *
 * <p>출고별 품목 CRUD 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/outbound-shipments/{shipmentId}/items")
@RequiredArgsConstructor
public class OutboundShipmentItemController {

  // private final OutboundShipmentItemService outboundShipmentItemService;

  /** 출고 품목 목록 조회 */
  @GetMapping
  public ApiResponse<List<OutboundShipmentItemResponse>> getOutboundShipmentItems(
      @PathVariable Long shipmentId, @Context RequestContext context) {
    throw new UnsupportedOperationException("OutboundShipmentItemService 구현 필요");
  }

  /** 출고 품목 추가 */
  @PostMapping
  public ApiResponse<OutboundShipmentItemResponse> addOutboundShipmentItem(
      @PathVariable Long shipmentId,
      @RequestBody @Valid CreateOutboundShipmentItemRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("OutboundShipmentItemService 구현 필요");
  }

  /** 출고 품목 수정 */
  @PatchMapping("/{itemId}")
  public ApiResponse<OutboundShipmentItemResponse> updateOutboundShipmentItem(
      @PathVariable Long shipmentId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdateOutboundShipmentItemRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("OutboundShipmentItemService 구현 필요");
  }

  /** 출고 품목 삭제 */
  @DeleteMapping("/{itemId}")
  public ApiResponse<Void> deleteOutboundShipmentItem(
      @PathVariable Long shipmentId, @PathVariable Long itemId, @Context RequestContext context) {
    throw new UnsupportedOperationException("OutboundShipmentItemService 구현 필요");
  }
}
