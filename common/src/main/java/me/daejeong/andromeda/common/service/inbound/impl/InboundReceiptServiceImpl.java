package me.daejeong.andromeda.common.service.inbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inbound.CompleteInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptCommand;
import me.daejeong.andromeda.common.repository.inbound.InboundReceiptRepository;
import me.daejeong.andromeda.common.service.inbound.InboundReceiptService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 입고 접수 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InboundReceiptServiceImpl implements InboundReceiptService {

  private final InboundReceiptRepository inboundReceiptRepository;

  @Override
  public List<InboundReceiptInfo> getInboundReceipts(
      InboundReceiptSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public InboundReceiptInfo getInboundReceipt(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptInfo createInboundReceipt(
      CreateInboundReceiptCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptInfo updateInboundReceipt(
      Long id, UpdateInboundReceiptCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteInboundReceipt(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptInfo inspectInboundReceipt(
      Long id, InspectInboundReceiptCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public InboundReceiptInfo completeInboundReceipt(
      Long id, CompleteInboundReceiptCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InboundReceiptInfo> getPendingInspection(PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
