package me.daejeong.andromeda.api.service.outbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.outbound.CompleteOutboundRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentRequest;
import me.daejeong.andromeda.api.dto.request.outbound.ShipOutboundRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentResponse;
import me.daejeong.andromeda.api.dto.response.outbound.ShipmentTrackingResponse;
import me.daejeong.andromeda.api.dto.search.OutboundShipmentSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 출고 배송 서비스 */
public interface OutboundShipmentService {

  /** 출고 배송 목록 조회 */
  List<OutboundShipmentResponse> getOutboundShipments(
      OutboundShipmentSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 출고 배송 상세 조회 */
  OutboundShipmentResponse getOutboundShipment(Long id, RequestContext context);

  /** 출고 배송 생성 */
  OutboundShipmentResponse createOutboundShipment(
      CreateOutboundShipmentRequest request, RequestContext context);

  /** 출고 배송 삭제 */
  void deleteOutboundShipment(Long id, RequestContext context);

  /** 출고 발송 */
  OutboundShipmentResponse shipOutbound(
      Long id, ShipOutboundRequest request, RequestContext context);

  /** 출고 완료 */
  OutboundShipmentResponse completeOutbound(
      Long id, CompleteOutboundRequest request, RequestContext context);

  /** 배송 추적 조회 */
  ShipmentTrackingResponse getShipmentTracking(Long id, RequestContext context);
}
