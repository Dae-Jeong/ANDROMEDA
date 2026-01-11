package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inventory.CreateStockLevelRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateStockLevelRequest;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelHistoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelResponse;
import me.daejeong.andromeda.api.dto.search.StockLevelSearchCriteria;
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
 * 재고 수준 관리 API
 *
 * <p>로케이션별 재고 수준 설정, 발주점/안전재고 관리 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/stock-levels")
@RequiredArgsConstructor
public class StockLevelController {

  // private final StockLevelService stockLevelService;

  /** 재고 수준 목록 조회 */
  @GetMapping
  public ApiResponse<List<StockLevelResponse>> getStockLevels(
      @ModelAttribute StockLevelSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }

  /** 재고 수준 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<StockLevelResponse> getStockLevel(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }

  /** 재고 수준 생성 */
  @PostMapping
  public ApiResponse<StockLevelResponse> createStockLevel(
      @RequestBody @Valid CreateStockLevelRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }

  /** 재고 수준 수정 (부분 수정, history 생성) */
  @PatchMapping("/{id}")
  public ApiResponse<StockLevelResponse> updateStockLevel(
      @PathVariable Long id,
      @RequestBody @Valid UpdateStockLevelRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }

  /** 재고 수준 삭제 */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteStockLevel(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }

  /** 재고 수준 변경 이력 조회 */
  @GetMapping("/{id}/history")
  public ApiResponse<List<StockLevelHistoryResponse>> getStockLevelHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }

  /** 발주 필요 재고 수준 목록 */
  @GetMapping("/reorder-needed")
  public ApiResponse<List<StockLevelResponse>> getReorderNeededStockLevels(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    throw new UnsupportedOperationException("StockLevelService 구현 필요");
  }
}
