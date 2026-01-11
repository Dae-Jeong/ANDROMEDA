package me.daejeong.andromeda.api.service.outbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.outbound.CreateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.request.outbound.UpdateOutboundShipmentItemRequest;
import me.daejeong.andromeda.api.dto.response.outbound.OutboundShipmentItemResponse;
import me.daejeong.andromeda.api.support.RequestContext;

/** 출고 배송 항목 서비스 */
public interface OutboundShipmentItemService {

  /** 출고 배송 항목 목록 조회 */
  List<OutboundShipmentItemResponse> getOutboundShipmentItems(
      Long shipmentId, RequestContext context);

  /** 출고 배송 항목 추가 */
  OutboundShipmentItemResponse addOutboundShipmentItem(
      Long shipmentId, CreateOutboundShipmentItemRequest request, RequestContext context);

  /** 출고 배송 항목 수정 */
  OutboundShipmentItemResponse updateOutboundShipmentItem(
      Long shipmentId,
      Long itemId,
      UpdateOutboundShipmentItemRequest request,
      RequestContext context);

  /** 출고 배송 항목 삭제 */
  void deleteOutboundShipmentItem(Long shipmentId, Long itemId, RequestContext context);
}
