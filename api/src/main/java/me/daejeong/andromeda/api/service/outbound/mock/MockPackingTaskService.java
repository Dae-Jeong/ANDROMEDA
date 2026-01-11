package me.daejeong.andromeda.api.service.outbound.mock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePackingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PackingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PackingTaskSearchCriteria;
import me.daejeong.andromeda.api.service.outbound.PackingTaskService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPackingTaskService implements PackingTaskService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, PackingTaskResponse> tasks = new ConcurrentHashMap<>();

  public MockPackingTaskService() {
    initMockData();
  }

  private void initMockData() {
    tasks.put(
        1L,
        PackingTaskResponse.builder()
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
  public List<PackingTaskResponse> getPackingTasks(
      PackingTaskSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(tasks.values());
  }

  @Override
  public PackingTaskResponse getPackingTask(Long id, RequestContext context) {
    return tasks.get(id);
  }

  @Override
  public PackingTaskResponse createPackingTask(
      CreatePackingTaskRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    PackingTaskResponse task =
        PackingTaskResponse.builder()
            .id(id)
            .taskNumber("PK-2024-" + String.format("%04d", id))
            .pickingTaskId(request.pickingTaskId())
            .pickingTaskNumber("PT-2024-0001")
            .salesOrderId(1L)
            .salesOrderNumber("SO-2024-0001")
            .customerName("고객")
            .status("PENDING")
            .priority(request.priority())
            .boxCount(0)
            .totalWeight(BigDecimal.ZERO)
            .notes(request.notes())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    tasks.put(id, task);
    return task;
  }

  @Override
  public PackingTaskResponse assignPackingTask(
      Long id, AssignPackingTaskRequest request, RequestContext context) {
    PackingTaskResponse existing = tasks.get(id);
    if (existing == null) return null;
    PackingTaskResponse updated =
        PackingTaskResponse.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .pickingTaskId(existing.pickingTaskId())
            .pickingTaskNumber(existing.pickingTaskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("ASSIGNED")
            .priority(existing.priority())
            .packerId(request.packerId())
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
  public PackingTaskResponse startPackingTask(Long id, RequestContext context) {
    PackingTaskResponse existing = tasks.get(id);
    if (existing == null) return null;
    PackingTaskResponse updated =
        PackingTaskResponse.builder()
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
  public PackingTaskResponse completePackingTask(
      Long id, CompletePackingTaskRequest request, RequestContext context) {
    PackingTaskResponse existing = tasks.get(id);
    if (existing == null) return null;
    PackingTaskResponse updated =
        PackingTaskResponse.builder()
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
            .boxCount(request.boxCount())
            .totalWeight(request.totalWeight())
            .notes(request.completionNotes())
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
  public List<PackingTaskResponse> getMyPackingTasks(
      CursorPageRequest page, RequestContext context) {
    return tasks.values().stream().filter(t -> context.userId().equals(t.packerId())).toList();
  }
}
