package me.daejeong.andromeda.common.repository.outbound;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.outbound.PickingTask;
import org.springframework.data.jpa.repository.JpaRepository;

/** 피킹 작업 Repository */
public interface PickingTaskRepository extends JpaRepository<PickingTask, Long> {

  /** 판매 주문별 피킹 작업 조회 */
  Optional<PickingTask> findBySalesOrderId(Long salesOrderId);

  /** 판매 주문의 피킹 작업 존재 여부 확인 */
  boolean existsBySalesOrderId(Long salesOrderId);

  /** 피커별 작업 목록 조회 */
  List<PickingTask> findByPickerId(Long pickerId);

  /** 피커의 특정 상태 작업 목록 조회 */
  List<PickingTask> findByPickerIdAndStatusIn(Long pickerId, List<String> statuses);

  /** 상태별 작업 목록 조회 */
  List<PickingTask> findByStatus(String status);
}
