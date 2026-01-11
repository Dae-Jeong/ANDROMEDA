package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLotRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLotRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotResponse;
import me.daejeong.andromeda.api.dto.search.LotSearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * LOT 관리 API
 *
 * <p>LOT CRUD, LOT별 재고 및 거래 이력, 유통기한 임박 LOT 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/lots")
@RequiredArgsConstructor
public class LotController {

  // private final LotService lotService;

  /** LOT 목록 조회 */
  @GetMapping
  public ApiResponse<List<LotResponse>> getLots(
      @ModelAttribute LotSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** LOT 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<LotResponse> getLot(@PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** LOT 생성 (입고 검수 시) */
  @PostMapping
  public ApiResponse<LotResponse> createLot(
      @RequestBody @Valid CreateLotRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** LOT 수정 (부분 수정) */
  @PatchMapping("/{id}")
  public ApiResponse<LotResponse> updateLot(
      @PathVariable Long id,
      @RequestBody @Valid UpdateLotRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** LOT 삭제 */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteLot(@PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** LOT별 재고 조회 (전체 로케이션) */
  @GetMapping("/{id}/inventory")
  public ApiResponse<LotInventoryResponse> getLotInventory(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** LOT별 거래 이력 조회 */
  @GetMapping("/{id}/transactions")
  public ApiResponse<List<InventoryTransactionResponse>> getLotTransactions(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }

  /** 유통기한 임박 LOT 목록 */
  @GetMapping("/expiring-soon")
  public ApiResponse<List<LotResponse>> getExpiringSoonLots(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    throw new UnsupportedOperationException("LotService 구현 필요");
  }
}
