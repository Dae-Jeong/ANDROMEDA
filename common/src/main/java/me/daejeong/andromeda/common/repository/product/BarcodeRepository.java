package me.daejeong.andromeda.common.repository.product;

import java.util.List;
import java.util.Optional;
import me.daejeong.andromeda.common.domain.product.Barcode;
import org.springframework.data.jpa.repository.JpaRepository;

/** 바코드 Repository */
public interface BarcodeRepository extends JpaRepository<Barcode, Long> {

  /** 바코드로 조회 */
  Optional<Barcode> findByBarcode(String barcode);

  /** 바코드 존재 여부 확인 */
  boolean existsByBarcode(String barcode);

  /** 제품별 바코드 목록 조회 */
  List<Barcode> findByProductId(Long productId);

  /** 제품의 주 바코드 조회 */
  Optional<Barcode> findByProductIdAndIsPrimaryTrue(Long productId);
}
