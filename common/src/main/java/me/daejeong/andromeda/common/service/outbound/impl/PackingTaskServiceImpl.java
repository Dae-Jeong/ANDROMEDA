package me.daejeong.andromeda.common.service.outbound.impl;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.common.domain.outbound.PackingTask;
import me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.exception.BusinessException;
import me.daejeong.andromeda.common.exception.ErrorCode;
import me.daejeong.andromeda.common.repository.outbound.PackingTaskRepository;
import me.daejeong.andromeda.common.repository.outbound.PickingTaskRepository;
import me.daejeong.andromeda.common.repository.user.UserRepository;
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
  private final PickingTaskRepository pickingTaskRepository;
  private final UserRepository userRepository;

  @Override
  public List<PackingTaskInfo> getPackingTasks(
      PackingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    List<PackingTask> packingTasks;

    if (condition.status() != null) {
      packingTasks = packingTaskRepository.findByStatus(condition.status());
    } else {
      packingTasks = packingTaskRepository.findAll();
    }

    return packingTasks.stream().map(this::toInfo).toList();
  }

  @Override
  public PackingTaskInfo getPackingTask(Long id, ServiceContext context) {
    var packingTask =
        packingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    return toInfo(packingTask);
  }

  @Override
  @Transactional
  public PackingTaskInfo createPackingTask(
      CreatePackingTaskCommand command, ServiceContext context) {
    var pickingTask =
        pickingTaskRepository
            .findById(command.pickingTaskId())
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    var taskNumber = generateTaskNumber();

    var packingTask =
        PackingTask.builder()
            .taskNumber(taskNumber)
            .pickingTask(pickingTask)
            .salesOrder(pickingTask.getSalesOrder())
            .priority(command.priority())
            .notes(command.notes())
            .createdBy(context.userId())
            .build();

    var saved = packingTaskRepository.save(packingTask);
    return toInfo(saved);
  }

  @Override
  @Transactional
  public PackingTaskInfo assignPackingTask(
      Long id, AssignPackingTaskCommand command, ServiceContext context) {
    var packingTask =
        packingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    var packer =
        userRepository
            .findByIdAndActiveTrue(command.packerId())
            .orElseThrow(() -> new BusinessException(ErrorCode.USER_001));

    packingTask.assign(packer, context.userId());

    return toInfo(packingTask);
  }

  @Override
  @Transactional
  public PackingTaskInfo startPackingTask(Long id, ServiceContext context) {
    var packingTask =
        packingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    packingTask.start(context.userId());

    return toInfo(packingTask);
  }

  @Override
  @Transactional
  public PackingTaskInfo completePackingTask(
      Long id, CompletePackingTaskCommand command, ServiceContext context) {
    var packingTask =
        packingTaskRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(ErrorCode.OUTBOUND_001));

    packingTask.complete(
        command.boxCount(), command.totalWeight(), command.completionNotes(), context.userId());

    return toInfo(packingTask);
  }

  @Override
  public List<PackingTaskInfo> getMyPackingTasks(PageRequest page, ServiceContext context) {
    var packingTasks =
        packingTaskRepository.findByPackerIdAndStatusIn(
            context.userId(), List.of("ASSIGNED", "IN_PROGRESS"));

    return packingTasks.stream().map(this::toInfo).toList();
  }

  private String generateTaskNumber() {
    return "PK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }

  private PackingTaskInfo toInfo(PackingTask packingTask) {
    var pickingTask = packingTask.getPickingTask();
    var salesOrder = packingTask.getSalesOrder();
    var customer = salesOrder.getCustomer();
    var packer = packingTask.getPacker();

    return PackingTaskInfo.builder()
        .id(packingTask.getId())
        .taskNumber(packingTask.getTaskNumber())
        .pickingTaskId(pickingTask.getId())
        .pickingTaskNumber(pickingTask.getTaskNumber())
        .salesOrderId(salesOrder.getId())
        .salesOrderNumber(salesOrder.getOrderNumber())
        .customerName(customer.getName())
        .status(packingTask.getStatus())
        .priority(packingTask.getPriority())
        .packerId(packer != null ? packer.getId() : null)
        .packerName(packer != null ? packer.getName() : null)
        .boxCount(packingTask.getBoxCount())
        .totalWeight(packingTask.getTotalWeight())
        .notes(packingTask.getNotes())
        .assignedAt(packingTask.getAssignedAt())
        .startedAt(packingTask.getStartedAt())
        .completedAt(packingTask.getCompletedAt())
        .createdAt(packingTask.getCreatedAt())
        .createdBy(packingTask.getCreatedBy())
        .build();
  }
}
