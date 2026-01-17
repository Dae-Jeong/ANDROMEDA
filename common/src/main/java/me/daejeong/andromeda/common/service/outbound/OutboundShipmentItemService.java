package me.daejeong.andromeda.common.service.outbound;

import java.util.List;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 출고 배송 항목 서비스 */
public interface OutboundShipmentItemService {

  /** 출고 배송 항목 목록 조회 */
  List<OutboundShipmentItemInfo> getOutboundShipmentItems(Long shipmentId, ServiceContext context);

  /** 출고 배송 항목 추가 */
  OutboundShipmentItemInfo addOutboundShipmentItem(
      Long shipmentId, CreateOutboundShipmentItemCommand command, ServiceContext context);

  /** 출고 배송 항목 수정 */
  OutboundShipmentItemInfo updateOutboundShipmentItem(
      Long shipmentId,
      Long itemId,
      UpdateOutboundShipmentItemCommand command,
      ServiceContext context);

  /** 출고 배송 항목 삭제 */
  void deleteOutboundShipmentItem(Long shipmentId, Long itemId, ServiceContext context);
}
