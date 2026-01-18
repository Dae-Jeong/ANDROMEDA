package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inventory.CreateLotCommand;
import me.daejeong.andromeda.common.dto.inventory.InventoryTransactionInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInfo;
import me.daejeong.andromeda.common.dto.inventory.LotInventoryInfo;
import me.daejeong.andromeda.common.dto.inventory.LotSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateLotCommand;
import me.daejeong.andromeda.common.repository.inventory.InventoryTransactionRepository;
import me.daejeong.andromeda.common.repository.inventory.LotRepository;
import me.daejeong.andromeda.common.service.inventory.LotService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** LOT 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LotServiceImpl implements LotService {

  private final LotRepository lotRepository;
  private final InventoryTransactionRepository inventoryTransactionRepository;

  @Override
  public List<LotInfo> getLots(
      LotSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public LotInfo getLot(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public LotInfo createLot(CreateLotCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public LotInfo updateLot(Long id, UpdateLotCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteLot(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public LotInventoryInfo getLotInventory(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<InventoryTransactionInfo> getLotTransactions(
      Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<LotInfo> getExpiringSoonLots(PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
