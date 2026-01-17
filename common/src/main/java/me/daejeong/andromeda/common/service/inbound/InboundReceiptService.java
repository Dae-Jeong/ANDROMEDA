package me.daejeong.andromeda.common.service.inbound;

import java.util.List;
import me.daejeong.andromeda.common.dto.inbound.CompleteInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.CreateInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptInfo;
import me.daejeong.andromeda.common.dto.inbound.InboundReceiptSearchCondition;
import me.daejeong.andromeda.common.dto.inbound.InspectInboundReceiptCommand;
import me.daejeong.andromeda.common.dto.inbound.UpdateInboundReceiptCommand;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 입고 접수 서비스 */
public interface InboundReceiptService {

  /** 입고 접수 목록 조회 */
  List<InboundReceiptInfo> getInboundReceipts(
      InboundReceiptSearchCondition condition, PageRequest page, ServiceContext context);

  /** 입고 접수 상세 조회 */
  InboundReceiptInfo getInboundReceipt(Long id, ServiceContext context);

  /** 입고 접수 생성 */
  InboundReceiptInfo createInboundReceipt(
      CreateInboundReceiptCommand command, ServiceContext context);

  /** 입고 접수 수정 */
  InboundReceiptInfo updateInboundReceipt(
      Long id, UpdateInboundReceiptCommand command, ServiceContext context);

  /** 입고 접수 삭제 */
  void deleteInboundReceipt(Long id, ServiceContext context);

  /** 입고 검수 */
  InboundReceiptInfo inspectInboundReceipt(
      Long id, InspectInboundReceiptCommand command, ServiceContext context);

  /** 입고 완료 */
  InboundReceiptInfo completeInboundReceipt(
      Long id, CompleteInboundReceiptCommand command, ServiceContext context);

  /** 검수 대기 입고 목록 조회 (PENDING 상태) */
  List<InboundReceiptInfo> getPendingInspection(PageRequest page, ServiceContext context);
}
