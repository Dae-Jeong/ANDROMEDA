package me.daejeong.andromeda.common.service.inventory;

import java.util.List;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 재고 거래 이력 서비스 */
public interface InventoryTransactionService {

  /** 재고 거래 이력 목록 조회 */
  List<InventoryTransactionInfo> getTransactions(
      InventoryTransactionSearchCondition condition, PageRequest page, ServiceContext context);

  /** 거래 상세 조회 */
  InventoryTransactionInfo getTransaction(Long transactionId, ServiceContext context);

  /** 참조 문서별 거래 조회 */
  List<InventoryTransactionInfo> getTransactionsByReference(
      String referenceType, Long referenceId, PageRequest page, ServiceContext context);

  /** 제품별 거래 이력 조회 */
  List<InventoryTransactionInfo> getTransactionsByProduct(
      Long productId, PageRequest page, ServiceContext context);

  /** LOT별 거래 이력 조회 */
  List<InventoryTransactionInfo> getTransactionsByLot(
      Long lotId, PageRequest page, ServiceContext context);

  /** 로케이션별 거래 이력 조회 */
  List<InventoryTransactionInfo> getTransactionsByLocation(
      Long locationId, PageRequest page, ServiceContext context);
}
