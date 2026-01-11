package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inventory.AdjustInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.MoveInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReleaseReserveRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReserveInventoryRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventorySearchCriteria;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 재고 관리 API
 *
 * <p>재고 조회, 재고 조정, 재고 이동, 재고 예약/해제 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

  // private final InventoryService inventoryService;

  /** 재고 목록 조회 */
  @GetMapping
  public ApiResponse<List<InventoryResponse>> getInventory(
      @ModelAttribute InventorySearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 재고 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<InventoryResponse> getInventoryById(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 재고 조정 (수량 보정) */
  @PostMapping("/adjust")
  public ApiResponse<InventoryTransactionResponse> adjustInventory(
      @RequestBody @Valid AdjustInventoryRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 재고 이동 (로케이션 간 이동) */
  @PostMapping("/move")
  public ApiResponse<InventoryTransactionResponse> moveInventory(
      @RequestBody @Valid MoveInventoryRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 재고 예약 (피킹 전) */
  @PostMapping("/reserve")
  public ApiResponse<InventoryResponse> reserveInventory(
      @RequestBody @Valid ReserveInventoryRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 재고 예약 해제 */
  @PostMapping("/release-reserve")
  public ApiResponse<InventoryResponse> releaseReserve(
      @RequestBody @Valid ReleaseReserveRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 가용 재고 조회 (available_quantity > 0) */
  @GetMapping("/available")
  public ApiResponse<List<InventoryResponse>> getAvailableInventory(
      @ModelAttribute InventorySearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }

  /** 재고 부족 목록 (available <= reorder_point) */
  @GetMapping("/low-stock")
  public ApiResponse<List<InventoryResponse>> getLowStockInventory(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    throw new UnsupportedOperationException("InventoryService 구현 필요");
  }
}
