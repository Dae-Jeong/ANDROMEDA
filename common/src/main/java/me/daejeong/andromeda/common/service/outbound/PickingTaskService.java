package me.daejeong.andromeda.common.service.outbound;

import java.util.List;
import me.daejeong.andromeda.common.dto.outbound.AssignPickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePickingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskLotInfo;
import me.daejeong.andromeda.common.dto.outbound.PickingTaskSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 피킹 작업 서비스 */
public interface PickingTaskService {

  /** 피킹 작업 목록 조회 */
  List<PickingTaskInfo> getPickingTasks(
      PickingTaskSearchCondition condition, PageRequest page, ServiceContext context);

  /** 피킹 작업 상세 조회 */
  PickingTaskInfo getPickingTask(Long id, ServiceContext context);

  /** 피킹 작업 생성 */
  PickingTaskInfo createPickingTask(CreatePickingTaskCommand command, ServiceContext context);

  /** 피킹 작업 할당 */
  PickingTaskInfo assignPickingTask(
      Long id, AssignPickingTaskCommand command, ServiceContext context);

  /** 피킹 작업 시작 */
  PickingTaskInfo startPickingTask(Long id, ServiceContext context);

  /** 피킹 작업 완료 */
  PickingTaskInfo completePickingTask(
      Long id, CompletePickingTaskCommand command, ServiceContext context);

  /** 피킹 작업 로트 목록 조회 */
  List<PickingTaskLotInfo> getPickingTaskLots(Long id, ServiceContext context);

  /** 내 피킹 작업 목록 조회 (현재 사용자에게 할당된 작업) */
  List<PickingTaskInfo> getMyPickingTasks(PageRequest page, ServiceContext context);
}
