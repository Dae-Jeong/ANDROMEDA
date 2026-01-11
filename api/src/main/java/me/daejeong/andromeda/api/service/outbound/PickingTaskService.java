package me.daejeong.andromeda.api.service.outbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePickingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePickingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskLotResponse;
import me.daejeong.andromeda.api.dto.response.outbound.PickingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PickingTaskSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 피킹 작업 서비스 */
public interface PickingTaskService {

  /** 피킹 작업 목록 조회 */
  List<PickingTaskResponse> getPickingTasks(
      PickingTaskSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 피킹 작업 상세 조회 */
  PickingTaskResponse getPickingTask(Long id, RequestContext context);

  /** 피킹 작업 생성 */
  PickingTaskResponse createPickingTask(CreatePickingTaskRequest request, RequestContext context);

  /** 피킹 작업 할당 */
  PickingTaskResponse assignPickingTask(
      Long id, AssignPickingTaskRequest request, RequestContext context);

  /** 피킹 작업 시작 */
  PickingTaskResponse startPickingTask(Long id, RequestContext context);

  /** 피킹 작업 완료 */
  PickingTaskResponse completePickingTask(
      Long id, CompletePickingTaskRequest request, RequestContext context);

  /** 피킹 작업 로트 목록 조회 */
  List<PickingTaskLotResponse> getPickingTaskLots(Long id, RequestContext context);

  /** 내 피킹 작업 목록 조회 (현재 사용자에게 할당된 작업) */
  List<PickingTaskResponse> getMyPickingTasks(CursorPageRequest page, RequestContext context);
}
