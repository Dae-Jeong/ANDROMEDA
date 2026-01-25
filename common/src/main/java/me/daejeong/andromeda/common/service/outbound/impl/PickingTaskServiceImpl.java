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
import me.daejeong.andromeda.common.repository.user.UserRepository;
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
  private final UserRepository userRepository;

  @Override
  public List<PickingTaskInfo> getPickingTasks(
      PickingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    List<PickingTask> pickingTasks;

    if (condition.status() != null) {
      pickingTasks = pickingTaskRepository.findByStatus(condition.status());
    } else {
      pickingTasks = pickingTaskRepository.findAll();
    }

    return pickingTasks.stream().map(this::toInfo).toList();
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
    var pickingTask =
        pickingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    var picker =
        userRepository
            .findByIdAndActiveTrue(command.pickerId())
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    pickingTask.assign(picker, context.userId());

    return toInfo(pickingTask);
  }

  @Override
  @Transactional
  public PickingTaskInfo startPickingTask(Long id, ServiceContext context) {
    var pickingTask =
        pickingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    pickingTask.start(context.userId());

    return toInfo(pickingTask);
  }

  @Override
  @Transactional
  public PickingTaskInfo completePickingTask(
      Long id, CompletePickingTaskCommand command, ServiceContext context) {
    var pickingTask =
        pickingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    pickingTask.complete(context.userId());

    return toInfo(pickingTask);
  }

  @Override
  public List<PickingTaskLotInfo> getPickingTaskLots(Long id, ServiceContext context) {
    var pickingTask =
        pickingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    // LOT 목록 정보 조회 (현재는 빈 목록 반환, 향후 실제 LOT 조회 로직 구현 필요)
    return List.of(
        PickingTaskLotInfo.builder()
            .pickingTaskId(pickingTask.getId())
            .orderNumber(pickingTask.getSalesOrder().getOrderNumber())
            .totalItemCount(0)
            .completedItemCount(0)
            .lots(List.of())
            .build());
  }

  @Override
  public List<PickingTaskInfo> getMyPickingTasks(PageRequest page, ServiceContext context) {
    var pickingTasks =
        pickingTaskRepository.findByPickerIdAndStatusIn(
            context.userId(), List.of("ASSIGNED", "IN_PROGRESS"));

    return pickingTasks.stream().map(this::toInfo).toList();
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
