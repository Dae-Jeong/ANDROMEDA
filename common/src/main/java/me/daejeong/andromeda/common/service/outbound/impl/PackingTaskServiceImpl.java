package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.repository.outbound.PackingTaskRepository;
import me.daejeong.andromeda.common.service.outbound.PackingTaskService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 패킹 작업 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PackingTaskServiceImpl implements PackingTaskService {

  private final PackingTaskRepository packingTaskRepository;

  @Override
  public List<PackingTaskInfo> getPackingTasks(
      PackingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public PackingTaskInfo getPackingTask(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PackingTaskInfo createPackingTask(
      CreatePackingTaskCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PackingTaskInfo assignPackingTask(
      Long id, AssignPackingTaskCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PackingTaskInfo startPackingTask(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PackingTaskInfo completePackingTask(
      Long id, CompletePackingTaskCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<PackingTaskInfo> getMyPackingTasks(PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
