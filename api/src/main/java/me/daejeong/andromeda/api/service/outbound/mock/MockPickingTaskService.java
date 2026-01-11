package me.daejeong.andromeda.api.service.outbound.mock;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePickingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskLotResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PickingTaskSearchCriteria;
import me.daejeong.andromeda.api.service.outbound.PickingTaskService;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("mock")
public class MockPickingTaskService implements PickingTaskService {

  private final AtomicLong idGenerator = new AtomicLong(100);
  private final Map<Long, PickingTaskResponse> tasks = new ConcurrentHashMap<>();

  public MockPickingTaskService() {
    initMockData();
  }

  private void initMockData() {
    tasks.put(
        1L,
        PickingTaskResponse.builder()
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
        PickingTaskResponse.builder()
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
  public List<PickingTaskResponse> getPickingTasks(
      PickingTaskSearchCriteria criteria, CursorPageRequest page, RequestContext context) {
    return new ArrayList<>(tasks.values());
  }

  @Override
  public PickingTaskResponse getPickingTask(Long id, RequestContext context) {
    return tasks.get(id);
  }

  @Override
  public PickingTaskResponse createPickingTask(
      CreatePickingTaskRequest request, RequestContext context) {
    Long id = idGenerator.incrementAndGet();
    PickingTaskResponse task =
        PickingTaskResponse.builder()
            .id(id)
            .taskNumber("PT-2024-" + String.format("%04d", id))
            .salesOrderId(request.salesOrderId())
            .salesOrderNumber("SO-2024-0001")
            .customerName("고객")
            .status("PENDING")
            .priority(request.priority())
            .notes(request.notes())
            .createdAt(LocalDateTime.now())
            .createdBy(context.userId())
            .build();
    tasks.put(id, task);
    return task;
  }

  @Override
  public PickingTaskResponse assignPickingTask(
      Long id, AssignPickingTaskRequest request, RequestContext context) {
    PickingTaskResponse existing = tasks.get(id);
    if (existing == null) return null;
    PickingTaskResponse updated =
        PickingTaskResponse.builder()
            .id(id)
            .taskNumber(existing.taskNumber())
            .salesOrderId(existing.salesOrderId())
            .salesOrderNumber(existing.salesOrderNumber())
            .customerName(existing.customerName())
            .status("ASSIGNED")
            .priority(existing.priority())
            .pickerId(request.pickerId())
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
  public PickingTaskResponse startPickingTask(Long id, RequestContext context) {
    PickingTaskResponse existing = tasks.get(id);
    if (existing == null) return null;
    PickingTaskResponse updated =
        PickingTaskResponse.builder()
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
  public PickingTaskResponse completePickingTask(
      Long id, CompletePickingTaskRequest request, RequestContext context) {
    PickingTaskResponse existing = tasks.get(id);
    if (existing == null) return null;
    PickingTaskResponse updated =
        PickingTaskResponse.builder()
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
  public List<PickingTaskLotResponse> getPickingTaskLots(Long id, RequestContext context) {
    return List.of(
        PickingTaskLotResponse.builder()
            .pickingTaskId(id)
            .orderNumber("SO-2024-0001")
            .totalItemCount(2)
            .completedItemCount(0)
            .lots(
                List.of(
                    PickingTaskLotResponse.PickingLotDetail.builder()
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
  public List<PickingTaskResponse> getMyPickingTasks(
      CursorPageRequest page, RequestContext context) {
    return tasks.values().stream().filter(t -> context.userId().equals(t.pickerId())).toList();
  }
}
