package me.daejeong.andromeda.api.controller.outbound;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePickingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskLotResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PickingTaskSearchCriteria;
import me.daejeong.andromeda.api.service.outbound.PickingTaskService;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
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
public class PickingTaskController {

  private final PickingTaskService pickingTaskService;

  /** 피킹 작업 목록 조회 */
  @GetMapping
  public ResponseEntity<ApiBody<List<PickingTaskResponse>>> getPickingTasks(
      @ModelAttribute PickingTaskSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.getPickingTasks(criteria, page, context));
  }

  /** 피킹 작업 상세 조회 */
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<PickingTaskResponse>> getPickingTask(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.getPickingTask(id, context));
  }

  /** 피킹 작업 생성 */
  @PostMapping
  public ResponseEntity<ApiBody<PickingTaskResponse>> createPickingTask(
      @RequestBody @Valid CreatePickingTaskRequest request, @Context RequestContext context) {
    return ApiResponse.created(pickingTaskService.createPickingTask(request, context));
  }

  /** 피커 할당 (액션) */
  @PostMapping("/{id}/assign")
  public ResponseEntity<ApiBody<PickingTaskResponse>> assignPickingTask(
      @PathVariable Long id,
      @RequestBody @Valid AssignPickingTaskRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.assignPickingTask(id, request, context));
  }

  /** 피킹 시작 (액션) */
  @PostMapping("/{id}/start")
  public ResponseEntity<ApiBody<PickingTaskResponse>> startPickingTask(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.startPickingTask(id, context));
  }

  /** 피킹 완료 (액션) */
  @PostMapping("/{id}/complete")
  public ResponseEntity<ApiBody<PickingTaskResponse>> completePickingTask(
      @PathVariable Long id,
      @RequestBody @Valid CompletePickingTaskRequest request,
      @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.completePickingTask(id, request, context));
  }

  /** 피킹 작업별 LOT 목록 조회 */
  @GetMapping("/{id}/lots")
  public ResponseEntity<ApiBody<List<PickingTaskLotResponse>>> getPickingTaskLots(
      @PathVariable Long id, @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.getPickingTaskLots(id, context));
  }

  /** 내 피킹 작업 목록 조회 (현재 사용자에게 할당된 작업) */
  @GetMapping("/my-tasks")
  public ResponseEntity<ApiBody<List<PickingTaskResponse>>> getMyPickingTasks(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    return ApiResponse.ok(pickingTaskService.getMyPickingTasks(page, context));
  }
}
