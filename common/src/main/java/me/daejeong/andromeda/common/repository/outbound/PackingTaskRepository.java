package me.daejeong.andromeda.common.repository.outbound;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.PackingTask;
import org.springframework.data.jpa.repository.JpaRepository;

/** 패킹 작업 Repository */
public interface PackingTaskRepository extends JpaRepository<PackingTask, Long> {

  /** 피킹 작업별 패킹 작업 조회 */
  Optional<PackingTask> findByPickingTaskId(Long pickingTaskId);

  /** 판매 주문별 패킹 작업 조회 */
  Optional<PackingTask> findBySalesOrderId(Long salesOrderId);

  /** 판매 주문의 완료된 패킹 작업 조회 */
  Optional<PackingTask> findBySalesOrderIdAndStatus(Long salesOrderId, String status);

  /** 패커별 작업 목록 조회 */
  List<PackingTask> findByPackerId(Long packerId);

  /** 패커의 특정 상태 작업 목록 조회 */
  List<PackingTask> findByPackerIdAndStatusIn(Long packerId, List<String> statuses);

  /** 상태별 작업 목록 조회 */
  List<PackingTask> findByStatus(String status);
}
