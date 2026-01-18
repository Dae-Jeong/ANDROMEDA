package me.daejeong.andromeda.common.service.inbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptItemInfo;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptItemCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptItemCommand;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptItemRepository;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptItemService;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 입고 접수 항목 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboundReceiptItemServiceImpl implements InboundReceiptItemService {

  private final InboundReceiptItemRepository inboundReceiptItemRepository;
  private final InboundReceiptRepository inboundReceiptRepository;

  @Override
  public List<InboundReceiptItemInfo> getInboundReceiptItems(
      Long receiptId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptItemInfo addInboundReceiptItem(
      Long receiptId, CreateInboundReceiptItemCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptItemInfo updateInboundReceiptItem(
      Long receiptId,
      Long itemId,
      UpdateInboundReceiptItemCommand command,
      ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteInboundReceiptItem(Long receiptId, Long itemId, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptItemInfo inspectInboundReceiptItem(
      Long receiptId,
      Long itemId,
      InspectInboundReceiptItemCommand command,
      ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
