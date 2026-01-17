package me.daejeong.andromeda.api.controller.outbound;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.outbound.PackingTaskDocs;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePackingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PackingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PackingTaskSearchCriteria;
import me.daejeong.andromeda.api.mapper.outbound.OutboundMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.outbound.PackingTaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 패킹 작업 관리 API
 *
 * <p>패킹 작업 조회, 생성, 할당, 완료 워크플로우 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/packing-tasks")
@RequiredArgsConstructor
@Tag(name = "패킹 작업", description = "패킹 작업 조회, 생성, 할당, 시작, 완료")
public class PackingTaskController {

  private final PackingTaskService packingTaskService;
  private final OutboundMapper outboundMapper;

  @ApiDocs(PackingTaskDocs.GetPackingTasks.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<PackingTaskResponse>>> getPackingTasks(
      @ModelAttribute PackingTaskSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = outboundMapper.toCondition(criteria);
    var pageRequest = outboundMapper.toPageRequest(page);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.getPackingTasks(condition, pageRequest, serviceContext);
    return ApiResponse.ok(outboundMapper.toPackingTaskResponseList(result));
  }

  @ApiDocs(PackingTaskDocs.GetPackingTask.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<PackingTaskResponse>> getPackingTask(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.getPackingTask(id, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PackingTaskDocs.CreatePackingTask.class)
  @PostMapping
  public ResponseEntity<ApiBody<PackingTaskResponse>> createPackingTask(
      @RequestBody @Valid CreatePackingTaskRequest request, @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.createPackingTask(command, serviceContext);
    return ApiResponse.created(outboundMapper.toResponse(result));
  }

  @ApiDocs(PackingTaskDocs.AssignPackingTask.class)
  @PostMapping("/{id}/assign")
  public ResponseEntity<ApiBody<PackingTaskResponse>> assignPackingTask(
      @PathVariable Long id,
      @RequestBody @Valid AssignPackingTaskRequest request,
      @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.assignPackingTask(id, command, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PackingTaskDocs.StartPackingTask.class)
  @PostMapping("/{id}/start")
  public ResponseEntity<ApiBody<PackingTaskResponse>> startPackingTask(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.startPackingTask(id, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PackingTaskDocs.CompletePackingTask.class)
  @PostMapping("/{id}/complete")
  public ResponseEntity<ApiBody<PackingTaskResponse>> completePackingTask(
      @PathVariable Long id,
      @RequestBody @Valid CompletePackingTaskRequest request,
      @Context RequestContext context) {
    var command = outboundMapper.toCommand(request);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.completePackingTask(id, command, serviceContext);
    return ApiResponse.ok(outboundMapper.toResponse(result));
  }

  @ApiDocs(PackingTaskDocs.GetMyPackingTasks.class)
  @GetMapping("/my-tasks")
  public ResponseEntity<ApiBody<List<PackingTaskResponse>>> getMyPackingTasks(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = outboundMapper.toPageRequest(page);
    var serviceContext = outboundMapper.toServiceContext(context);
    var result = packingTaskService.getMyPackingTasks(pageRequest, serviceContext);
    return ApiResponse.ok(outboundMapper.toPackingTaskResponseList(result));
  }
}
