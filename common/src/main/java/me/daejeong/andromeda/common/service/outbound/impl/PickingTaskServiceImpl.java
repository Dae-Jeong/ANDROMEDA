package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.outbound.PickingTask;
import me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskLotInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
import me.daejeong.andromeda.common.repository.sales.SalesOrderRepository;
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
  private final SalesOrderRepository salesOrderRepository;

  @Override
  public List<PickingTaskInfo> getPickingTasks(
      PickingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    throw new UnsupportedOperationException("Not implemented yet");
  }

  @Override
  public PickingTaskInfo getPickingTask(Long id, ServiceContext context) {
    var pickingTask =
        pickingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    return toInfo(pickingTask);
  }

  @Override
  @Transactional
  public PickingTaskInfo createPickingTask(
      CreatePickingTaskCommand command, ServiceContext context) {
    var salesOrder =
        salesOrderRepository
            .findById(command.salesOrderId())
            .orElseThrow(() -> new BusinessException(ErrorCode.SALES_001));

    var taskNumber = generateTaskNumber();

    var pickingTask =
        PickingTask.builder()
            .taskNumber(taskNumber)
            .salesOrder(salesOrder)
            .priority(command.priority())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = pickingTaskRepository.save(pickingTask);
    return toInfo(saved);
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

  private String generateTaskNumber() {
    return "PT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }

  private PickingTaskInfo toInfo(PickingTask pickingTask) {
    var salesOrder = pickingTask.getSalesOrder();
    var customer = salesOrder.getCustomer();
    var picker = pickingTask.getPicker();

    return PickingTaskInfo.builder()
        .id(pickingTask.getId())
        .taskNumber(pickingTask.getTaskNumber())
        .salesOrderId(salesOrder.getId())
        .salesOrderNumber(salesOrder.getOrderNumber())
        .customerName(customer.getName())
        .status(pickingTask.getStatus())
        .priority(pickingTask.getPriority())
        .pickerId(picker != null ? picker.getId() : null)
        .pickerName(picker != null ? picker.getName() : null)
        .pickingList(List.of())
        .notes(pickingTask.getNotes())
        .assignedAt(pickingTask.getAssignedAt())
        .startedAt(pickingTask.getStartedAt())
        .completedAt(pickingTask.getCompletedAt())
        .createdAt(pickingTask.getCreatedAt())
        .createdBy(pickingTask.getCreatedBy())
        .build();
  }
}
