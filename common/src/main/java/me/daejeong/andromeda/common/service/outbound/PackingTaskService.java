package me.daejeong.andromeda.common.service.outbound;

import java.util.List;
import me.daejeong.andromeda.common.dto.outbound.AssignPackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CompletePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.CreatePackingTaskCommand;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskInfo;
import me.daejeong.andromeda.common.dto.outbound.PackingTaskSearchCondition;
import me.daejeong.andromeda.common.support.PageRequest;
import me.daejeong.andromeda.common.support.ServiceContext;

/** 패킹 작업 서비스 */
public interface PackingTaskService {

  /** 패킹 작업 목록 조회 */
  List<PackingTaskInfo> getPackingTasks(
      PackingTaskSearchCondition condition, PageRequest page, ServiceContext context);

  /** 패킹 작업 상세 조회 */
  PackingTaskInfo getPackingTask(Long id, ServiceContext context);

  /** 패킹 작업 생성 */
  PackingTaskInfo createPackingTask(CreatePackingTaskCommand command, ServiceContext context);

  /** 패킹 작업 할당 */
  PackingTaskInfo assignPackingTask(
      Long id, AssignPackingTaskCommand command, ServiceContext context);

  /** 패킹 작업 시작 */
  PackingTaskInfo startPackingTask(Long id, ServiceContext context);

  /** 패킹 작업 완료 */
  PackingTaskInfo completePackingTask(
      Long id, CompletePackingTaskCommand command, ServiceContext context);

  /** 내 패킹 작업 목록 조회 (현재 사용자에게 할당된 작업) */
  List<PackingTaskInfo> getMyPackingTasks(PageRequest page, ServiceContext context);
}
