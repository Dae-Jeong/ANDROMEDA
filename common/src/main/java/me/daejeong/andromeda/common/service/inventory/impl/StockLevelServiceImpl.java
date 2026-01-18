package me.daejeong.andromeda.common.service.inventory.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.inventory.CreateStockLevelCommand;
import me.daejeong.andromeda.common.dto.inventory.StockLevelHistoryInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelInfo;
import me.daejeong.andromeda.common.dto.inventory.StockLevelSearchCondition;
import me.daejeong.andromeda.common.dto.inventory.UpdateStockLevelCommand;
import me.daejeong.andromeda.common.repository.inventory.StockLevelRepository;
import me.daejeong.andromeda.common.service.inventory.StockLevelService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 수준 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockLevelServiceImpl implements StockLevelService {

  private final StockLevelRepository stockLevelRepository;

  @Override
  public List<StockLevelInfo> getStockLevels(
      StockLevelSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public StockLevelInfo getStockLevel(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public StockLevelInfo createStockLevel(CreateStockLevelCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public StockLevelInfo updateStockLevel(
      Long id, UpdateStockLevelCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public void deleteStockLevel(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<StockLevelHistoryInfo> getStockLevelHistory(
      Long id, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<StockLevelInfo> getReorderNeededStockLevels(
      PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
