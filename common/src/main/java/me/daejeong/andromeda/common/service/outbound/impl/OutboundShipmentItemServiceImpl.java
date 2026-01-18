package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.outbound.CreateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.dto.outbound.OutboundShipmentItemInfo;
import me.daejeong.andromeda.common.dto.outbound.UpdateOutboundShipmentItemCommand;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentItemRepository;
import me.daejeong.andromeda.common.repository.outbound.OutboundShipmentRepository;
import me.daejeong.andromeda.common.service.outbound.OutboundShipmentItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 출고 배송 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutboundShipmentItemServiceImpl implements OutboundShipmentItemService {

  private final OutboundShipmentItemRepository outboundShipmentItemRepository;
  private final OutboundShipmentRepository outboundShipmentRepository;

  @Override
  public List<OutboundShipmentItemInfo> getOutboundShipmentItems(
      Long shipmentId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public OutboundShipmentItemInfo addOutboundShipmentItem(
      Long shipmentId, CreateOutboundShipmentItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public OutboundShipmentItemInfo updateOutboundShipmentItem(
      Long shipmentId,
      Long itemId,
      UpdateOutboundShipmentItemCommand command,
      ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteOutboundShipmentItem(Long shipmentId, Long itemId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
