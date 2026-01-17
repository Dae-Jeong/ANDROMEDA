package me.daejeong.andromeda.api.mock.outbound;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskLotInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.service.outbound.PickingTaskService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPickingTaskService implements PickingTaskService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, PickingTaskInfo> tasks = new ConcurrentHashMap<>();

  public MockPickingTaskService() {
    initMockData();
  }

  private void initMockData() {
    tasks.put(
        1L,
        PickingTaskInfo.builder()
            .id(1L)
            .taskNumber("PT-2024-0001")
            .salesOrderId(1L)
            .salesOrderNumber("SO-2024-0001")
            .customerName("고객A")
            .status("PENDING")
            .priority(1)
            .pickerId(null)
            .pickerName(null)
            .notes("긴급 출고")
            .createdAt(LocalDateTime.now().minusHours(2))
            .createdBy(1L)
            .build());
    tasks.put(
        2L,
        PickingTaskInfo.builder()
            .id(2L)
            .taskNumber("PT-2024-0002")
            .salesOrderId(2L)
            .salesOrderNumber("SO-2024-0002")
            .customerName("고객B")
            .status("IN_PROGRESS")
            .priority(2)
            .pickerId(3L)
            .pickerName("staff")
            .notes(null)
            .assignedAt(LocalDateTime.now().minusHours(1))
            .startedAt(LocalDateTime.now().minusMinutes(30))
            .createdAt(LocalDateTime.now().minusHours(3))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<PickingTaskInfo> getPickingTasks(
      PickingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(tasks.values());
  }

  @Override
  public PickingTaskInfo getPickingTask(Long id, ServiceContext context) {
    return tasks.get(id);
  }

  @Override
  public PickingTaskInfo createPickingTask(
      CreatePickingTaskCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    PickingTaskInfo task =
        PickingTaskInfo.builder()
            .id(id)
            .taskNumber("PT-2024-" + String.format("%04d", id))
            .salesOrderId(command.salesOrderId())
            .salesOrderNumber("SO-2024-0001")
            .customerName("고객")
            .status("PENDING")
            .priority(command.priority())
            .notes(command.notes())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    tasks.put(id, task);
    return task;
  }

  @Override
  public PickingTaskInfo assignPickingTask(
      Long id, AssignPickingTaskCommand command, ServiceContext context) {
    PickingTaskInfo existing = tasks.get(id);
    if (existing == null) return null;
    PickingTaskInfo updated =
        PickingTaskInfo.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("ASSIGNED")
            .priority(existing.priority())
            .pickerId(command.pickerId())
            .pickerName("피커")
            .notes(existing.notes())
            .assignedAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    tasks.put(id, updated);
    return updated;
  }

  @Override
  public PickingTaskInfo startPickingTask(Long id, ServiceContext context) {
    PickingTaskInfo existing = tasks.get(id);
    if (existing == null) return null;
    PickingTaskInfo updated =
        PickingTaskInfo.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("IN_PROGRESS")
            .priority(existing.priority())
            .pickerId(existing.pickerId())
            .pickerName(existing.pickerName())
            .notes(existing.notes())
            .assignedAt(existing.assignedAt())
            .startedAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    tasks.put(id, updated);
    return updated;
  }

  @Override
  public PickingTaskInfo completePickingTask(
      Long id, CompletePickingTaskCommand command, ServiceContext context) {
    PickingTaskInfo existing = tasks.get(id);
    if (existing == null) return null;
    PickingTaskInfo updated =
        PickingTaskInfo.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("COMPLETED")
            .priority(existing.priority())
            .pickerId(existing.pickerId())
            .pickerName(existing.pickerName())
            .notes(existing.notes())
            .assignedAt(existing.assignedAt())
            .startedAt(existing.startedAt())
            .completedAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    tasks.put(id, updated);
    return updated;
  }

  @Override
  public List<PickingTaskLotInfo> getPickingTaskLots(Long id, ServiceContext context) {
    return List.of(
        PickingTaskLotInfo.builder()
            .pickingTaskId(id)
            .orderNumber("SO-2024-0001")
            .totalItemCount(2)
            .completedItemCount(0)
            .lots(
                List.of(
                    PickingTaskLotInfo.PickingLotDetailInfo.builder()
                        .allocationId(1L)
                        .productId(1L)
                        .productCode("PRD001")
                        .productName("노트북 A")
                        .baseUnitCode("EA")
                        .lotId(1L)
                        .lotNumber("LOT001")
                        .manufactureDate(LocalDate.now().minusMonths(1))
                        .expirationDate(LocalDate.now().plusYears(1))
                        .locationId(1L)
                        .locationCode("A-01-01")
                        .pickQuantity(BigDecimal.valueOf(2))
                        .pickedQuantity(BigDecimal.ZERO)
                        .picked(false)
                        .pickingOrder(1)
                        .build()))
            .build());
  }

  @Override
  public List<PickingTaskInfo> getMyPickingTasks(PageRequest page, ServiceContext context) {
    return tasks.values().stream().filter(t -> context.userId().equals(t.pickerId())).toList();
  }
}
