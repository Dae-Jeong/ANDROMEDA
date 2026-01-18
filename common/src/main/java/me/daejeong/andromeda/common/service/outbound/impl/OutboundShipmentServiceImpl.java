package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.outbound.CompleteOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentInfo;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentSearchCondition;
import me.daejeong.andromeda.common.dto.outbound.ShipOutboundCommand;
import me.daejeong.andromeda.common.dto.outbound.ShipmentTrackingInfo;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 출고 배송 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutboundShipmentServiceImpl implements OutboundShipmentService {

  private final OutboundShipmentRepository outboundShipmentRepository;

  @Override
  public List<OutboundShipmentInfo> getOutboundShipments(
      OutboundShipmentSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public OutboundShipmentInfo getOutboundShipment(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public OutboundShipmentInfo createOutboundShipment(
      CreateOutboundShipmentCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteOutboundShipment(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public OutboundShipmentInfo shipOutbound(
      Long id, ShipOutboundCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public OutboundShipmentInfo completeOutbound(
      Long id, CompleteOutboundCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public ShipmentTrackingInfo getShipmentTracking(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
