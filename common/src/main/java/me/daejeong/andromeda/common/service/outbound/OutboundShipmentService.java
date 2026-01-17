package me.daejeong.andromeda.common.service.outbound;

import java.util.List;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.ShipmentTrackingInfo;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 출고 배송 서비스 */
public interface OutboundShipmentService {

  /** 출고 배송 목록 조회 */
  List<OutboundShipmentInfo> getOutboundShipments(
      OutboundShipmentSearchCondition condition, PageRequest page, ServiceContext context);

  /** 출고 배송 상세 조회 */
  OutboundShipmentInfo getOutboundShipment(Long id, ServiceContext context);

  /** 출고 배송 생성 */
  OutboundShipmentInfo createOutboundShipment(
      CreateOutboundShipmentCommand command, ServiceContext context);

  /** 출고 배송 삭제 */
  void deleteOutboundShipment(Long id, ServiceContext context);

  /** 출고 발송 */
  OutboundShipmentInfo shipOutbound(Long id, ShipOutboundCommand command, ServiceContext context);

  /** 출고 완료 */
  OutboundShipmentInfo completeOutbound(
      Long id, CompleteOutboundCommand command, ServiceContext context);

  /** 배송 추적 조회 */
  ShipmentTrackingInfo getShipmentTracking(Long id, ServiceContext context);
}
