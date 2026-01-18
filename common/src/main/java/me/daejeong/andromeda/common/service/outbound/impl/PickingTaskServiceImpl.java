package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskLotInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
import me.daejeong.andromeda.common.service.outbound.PickingTaskService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 피킹 작업 서비스 구현체 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PickingTaskServiceImpl implements PickingTaskService {

  private final PickingTaskRepository pickingTaskRepository;

  @Override
  public List<PickingTaskInfo> getPickingTasks(
      PickingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public PickingTaskInfo getPickingTask(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PickingTaskInfo createPickingTask(
      CreatePickingTaskCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PickingTaskInfo assignPickingTask(
      Long id, AssignPickingTaskCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PickingTaskInfo startPickingTask(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  @Transactional
  public PickingTaskInfo completePickingTask(
      Long id, CompletePickingTaskCommand command, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<PickingTaskLotInfo> getPickingTaskLots(Long id, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public List<PickingTaskInfo> getMyPickingTasks(PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }
}
