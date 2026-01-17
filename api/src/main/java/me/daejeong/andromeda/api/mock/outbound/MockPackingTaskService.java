package me.daejeong.andromeda.api.mock.outbound;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.service.outbound.PackingTaskService;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPackingTaskService implements PackingTaskService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, PackingTaskInfo> tasks = new ConcurrentHashMap<>();

  public MockPackingTaskService() {
    initMockData();
  }

  private void initMockData() {
    tasks.put(
        1L,
        PackingTaskInfo.builder()
            .id(1L)
            .taskNumber("PK-2024-0001")
            .pickingTaskId(2L)
            .pickingTaskNumber("PT-2024-0002")
            .salesOrderId(2L)
            .salesOrderNumber("SO-2024-0002")
            .customerName("고객B")
            .status("PENDING")
            .priority(1)
            .packerId(null)
            .packerName(null)
            .boxCount(0)
            .totalWeight(BigDecimal.ZERO)
            .notes(null)
            .createdAt(LocalDateTime.now().minusHours(1))
            .createdBy(1L)
            .build());
  }

  @Override
  public List<PackingTaskInfo> getPackingTasks(
      PackingTaskSearchCondition condition, PageRequest page, ServiceContext context) {
    return new ArrayList<>(tasks.values());
  }

  @Override
  public PackingTaskInfo getPackingTask(Long id, ServiceContext context) {
    return tasks.get(id);
  }

  @Override
  public PackingTaskInfo createPackingTask(
      CreatePackingTaskCommand command, ServiceContext context) {
    Long id = idGenerator.incrementAndGet();
    PackingTaskInfo task =
        PackingTaskInfo.builder()
            .id(id)
            .taskNumber("PK-2024-" + String.format("%04d", id))
            .pickingTaskId(command.pickingTaskId())
            .pickingTaskNumber("PT-2024-0001")
            .salesOrderId(1L)
            .salesOrderNumber("SO-2024-0001")
            .customerName("고객")
            .status("PENDING")
            .priority(command.priority())
            .boxCount(0)
            .totalWeight(BigDecimal.ZERO)
            .notes(command.notes())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    tasks.put(id, task);
    return task;
  }

  @Override
  public PackingTaskInfo assignPackingTask(
      Long id, AssignPackingTaskCommand command, ServiceContext context) {
    PackingTaskInfo existing = tasks.get(id);
    if (existing == null) return null;
    PackingTaskInfo updated =
        PackingTaskInfo.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .pickingTaskId(existing.pickingTaskId())
            .pickingTaskNumber(existing.pickingTaskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("ASSIGNED")
            .priority(existing.priority())
            .packerId(command.packerId())
            .packerName("패커")
            .boxCount(existing.boxCount())
            .totalWeight(existing.totalWeight())
            .notes(existing.notes())
            .assignedAt(LocalDateTime.now())
            .createdAt(existing.createdAt())
            .createdBy(existing.createdBy())
            .build();
    tasks.put(id, updated);
    return updated;
  }

  @Override
  public PackingTaskInfo startPackingTask(Long id, ServiceContext context) {
    PackingTaskInfo existing = tasks.get(id);
    if (existing == null) return null;
    PackingTaskInfo updated =
        PackingTaskInfo.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .pickingTaskId(existing.pickingTaskId())
            .pickingTaskNumber(existing.pickingTaskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("IN_PROGRESS")
            .priority(existing.priority())
            .packerId(existing.packerId())
            .packerName(existing.packerName())
            .boxCount(existing.boxCount())
            .totalWeight(existing.totalWeight())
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
  public PackingTaskInfo completePackingTask(
      Long id, CompletePackingTaskCommand command, ServiceContext context) {
    PackingTaskInfo existing = tasks.get(id);
    if (existing == null) return null;
    PackingTaskInfo updated =
        PackingTaskInfo.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .pickingTaskId(existing.pickingTaskId())
            .pickingTaskNumber(existing.pickingTaskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("COMPLETED")
            .priority(existing.priority())
            .packerId(existing.packerId())
            .packerName(existing.packerName())
            .boxCount(command.boxCount())
            .totalWeight(command.totalWeight())
            .notes(command.completionNotes())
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
  public List<PackingTaskInfo> getMyPackingTasks(PageRequest page, ServiceContext context) {
    return tasks.values().stream().filter(t -> context.userId().equals(t.packerId())).toList();
  }
}
