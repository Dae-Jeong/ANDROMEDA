package me.daejeong.andromeda.api.service.outbound;

import java.util.List;
import me.daejeong.andromeda.api.dto.request.outbound.AssignPackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CompletePackingTaskRequest;
import me.daejeong.andromeda.api.dto.request.outbound.CreatePackingTaskRequest;
import me.daejeong.andromeda.api.dto.response.outbound.PackingTaskResponse;
import me.daejeong.andromeda.api.dto.search.PackingTaskSearchCriteria;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;

/** 패킹 작업 서비스 */
public interface PackingTaskService {

  /** 패킹 작업 목록 조회 */
  List<PackingTaskResponse> getPackingTasks(
      PackingTaskSearchCriteria criteria, CursorPageRequest page, RequestContext context);

  /** 패킹 작업 상세 조회 */
  PackingTaskResponse getPackingTask(Long id, RequestContext context);

  /** 패킹 작업 생성 */
  PackingTaskResponse createPackingTask(CreatePackingTaskRequest request, RequestContext context);

  /** 패킹 작업 할당 */
  PackingTaskResponse assignPackingTask(
      Long id, AssignPackingTaskRequest request, RequestContext context);

  /** 패킹 작업 시작 */
  PackingTaskResponse startPackingTask(Long id, RequestContext context);

  /** 패킹 작업 완료 */
  PackingTaskResponse completePackingTask(
      Long id, CompletePackingTaskRequest request, RequestContext context);

  /** 내 패킹 작업 목록 조회 (현재 사용자에게 할당된 작업) */
  List<PackingTaskResponse> getMyPackingTasks(CursorPageRequest page, RequestContext context);
}
