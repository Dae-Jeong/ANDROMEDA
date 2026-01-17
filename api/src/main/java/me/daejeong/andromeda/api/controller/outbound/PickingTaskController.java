package me.daejeong.andromeda.api.controller.outbound;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.outbound.PickingTaskDocs;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePickingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskLotResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PickingTaskSearchCriteria;
import me.daejeong.andromeda.api.mapper.outbound.OutboundMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.outbound.PickingTaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 피킹 작업 관리 API
 *
 * <p>피킹 작업 조회, 생성, 할당, 완료 워크플로우 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/picking-tasks")
@RequiredArgsConstructor
@Tag(name = "피킹 작업", description = "피킹 작업 조회, 생성, 할당, 시작, 완료")
public class PickingTaskController {

  private final PickingTaskService pickingTaskService;
  private final OutboundMapper outboundMapper;

  @ApiDocs(PickingTaskDocs.GetPickingTasks.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<PickingTaskResponse>>> getPickingTasks(
      @ModelAttribute PickingTaskSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = outboundMapper.toCondition(criteria);
    var pageRequest = outboundMapper.toPageRequest(page);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.getPickingTasks(condition, pageRequest, serviceContext);
    return ApiResponse.ok(outboundMapper.toPickingTaskResponseList(result));
  }

  @ApiDocs(PickingTaskDocs.GetPickingTask.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<PickingTaskResponse>> getPickingTask(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.getPickingTask(id, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PickingTaskDocs.CreatePickingTask.class)
  @PostMapping
  public ResponseEntity<ApiBody<PickingTaskResponse>> createPickingTask(
      @RequestBody @Valid CreatePickingTaskRequest request, @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.createPickingTask(command, serviceContext);
    return ApiResponse.created(outboundMapper.toResponse(result));
  }

  @ApiDocs(PickingTaskDocs.AssignPickingTask.class)
  @PostMapping("/{id}/assign")
  public ResponseEntity<ApiBody<PickingTaskResponse>> assignPickingTask(
      @PathVariable Long id,
      @RequestBody @Valid AssignPickingTaskRequest request,
      @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.assignPickingTask(id, command, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PickingTaskDocs.StartPickingTask.class)
  @PostMapping("/{id}/start")
  public ResponseEntity<ApiBody<PickingTaskResponse>> startPickingTask(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.startPickingTask(id, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PickingTaskDocs.CompletePickingTask.class)
  @PostMapping("/{id}/complete")
  public ResponseEntity<ApiBody<PickingTaskResponse>> completePickingTask(
      @PathVariable Long id,
      @RequestBody @Valid CompletePickingTaskRequest request,
      @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.completePickingTask(id, command, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PickingTaskDocs.GetPickingTaskLots.class)
  @GetMapping("/{id}/lots")
  public ResponseEntity<ApiBody<List<PickingTaskLotResponse>>> getPickingTaskLots(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.getPickingTaskLots(id, serviceContext);
    return ApiResponse.ok(outboundMapper.toPickingTaskLotResponseList(result));
  }

  @ApiDocs(PickingTaskDocs.GetMyPickingTasks.class)
  @GetMapping("/my-tasks")
  public ResponseEntity<ApiBody<List<PickingTaskResponse>>> getMyPickingTasks(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = outboundMapper.toPageRequest(page);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = pickingTaskService.getMyPickingTasks(pageRequest, serviceContext);
    return ApiResponse.ok(outboundMapper.toPickingTaskResponseList(result));
  }
}
