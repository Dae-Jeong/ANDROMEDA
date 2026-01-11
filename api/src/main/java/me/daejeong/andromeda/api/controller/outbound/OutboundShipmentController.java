package me.daejeong.andromeda.api.controller.outbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.outbound.CompleteOutboundRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentRequest;
import me.daejeong.andromeda.api.dto.request.outbound.ShipOutboundRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse;
import me.daejeong.andromeda.api.dto.response.outbound.ShipmentTrackingResponse;
import me.daejeong.andromeda.api.dto.search.OutboundShipmentSearchCriteria;
import me.daejeong.andromeda.api.service.outbound.OutboundShipmentService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 출고 배송 관리 API
 *
 * <p>출고 CRUD, 배송 시작/완료 워크플로우, 배송 추적 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/outbound-shipments")
@RequiredArgsConstructor
public class OutboundShipmentController {

  private final OutboundShipmentService outboundShipmentService;

  /** 출고 배송 목록 조회 */
  @GetMapping
  public ResponseEntity<ApiBody<List<OutboundShipmentResponse>>> getOutboundShipments(
      @ModelAttribute OutboundShipmentSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(outboundShipmentService.getOutboundShipments(criteria, page, context));
  }

  /** 출고 배송 상세 조회 */
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<OutboundShipmentResponse>> getOutboundShipment(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(outboundShipmentService.getOutboundShipment(id, context));
  }

  /** 출고 배송 생성 */
  @PostMapping
  public ResponseEntity<ApiBody<OutboundShipmentResponse>> createOutboundShipment(
      @RequestBody @Valid CreateOutboundShipmentRequest request, @Context RequestContext context) {
    return ApiResponse.created(outboundShipmentService.createOutboundShipment(request, context));
  }

  /** 출고 배송 삭제 (PENDING 상태만) */
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteOutboundShipment(
      @PathVariable Long id, @Context RequestContext context) {
    outboundShipmentService.deleteOutboundShipment(id, context);
    return ApiResponse.noContent();
  }

  /** 배송 시작 (액션) - 재고 차감 */
  @PostMapping("/{id}/ship")
  public ResponseEntity<ApiBody<OutboundShipmentResponse>> shipOutbound(
      @PathVariable Long id,
      @RequestBody @Valid ShipOutboundRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(outboundShipmentService.shipOutbound(id, request, context));
  }

  /** 배송 완료 (액션) */
  @PostMapping("/{id}/complete")
  public ResponseEntity<ApiBody<OutboundShipmentResponse>> completeOutbound(
      @PathVariable Long id,
      @RequestBody @Valid CompleteOutboundRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(outboundShipmentService.completeOutbound(id, request, context));
  }

  /** 배송 추적 조회 */
  @GetMapping("/{id}/tracking")
  public ResponseEntity<ApiBody<ShipmentTrackingResponse>> getShipmentTracking(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(outboundShipmentService.getShipmentTracking(id, context));
  }
}
