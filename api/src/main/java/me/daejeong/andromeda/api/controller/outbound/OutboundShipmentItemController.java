package me.daejeong.andromeda.api.controller.outbound;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.outbound.OutboundShipmentItemDocs;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.request.outbound.UpdateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentItemResponse;
import me.daejeong.andromeda.api.mapper.outbound.OutboundMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentItemService;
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
 * 출고 배송 품목 관리 API
 *
 * <p>출고별 품목 CRUD 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/outbound-shipments/{shipmentId}/items")
@RequiredArgsConstructor
@Tag(name = "출고 품목", description = "출고별 품목 CRUD")
public class OutboundShipmentItemController {

  private final OutboundShipmentItemService outboundShipmentItemService;
  private final OutboundMapper outboundMapper;

  @ApiDocs(OutboundShipmentItemDocs.GetOutboundShipmentItems.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<OutboundShipmentItemResponse>>> getOutboundShipmentItems(
      @PathVariable Long shipmentId, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = outboundShipmentItemService.getOutboundShipmentItems(shipmentId, serviceContext);
    return ApiResponse.ok(outboundMapper.toOutboundShipmentItemResponseList(result));
  }

  @ApiDocs(OutboundShipmentItemDocs.AddOutboundShipmentItem.class)
  @PostMapping
  public ResponseEntity<ApiBody<OutboundShipmentItemResponse>> addOutboundShipmentItem(
      @PathVariable Long shipmentId,
      @RequestBody @Valid CreateOutboundShipmentItemRequest request,
      @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result =
        outboundShipmentItemService.addOutboundShipmentItem(shipmentId, command, serviceContext);
    return ApiResponse.created(outboundMapper.toResponse(result));
  }

  @ApiDocs(OutboundShipmentItemDocs.UpdateOutboundShipmentItem.class)
  @PatchMapping("/{itemId}")
  public ResponseEntity<ApiBody<OutboundShipmentItemResponse>> updateOutboundShipmentItem(
      @PathVariable Long shipmentId,
      @PathVariable Long itemId,
      @RequestBody @Valid UpdateOutboundShipmentItemRequest request,
      @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result =
        outboundShipmentItemService.updateOutboundShipmentItem(
            shipmentId, itemId, command, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(OutboundShipmentItemDocs.DeleteOutboundShipmentItem.class)
  @DeleteMapping("/{itemId}")
  public ResponseEntity<Void> deleteOutboundShipmentItem(
      @PathVariable Long shipmentId, @PathVariable Long itemId, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    outboundShipmentItemService.deleteOutboundShipmentItem(shipmentId, itemId, serviceContext);
    return ApiResponse.noContent();
  }
}
