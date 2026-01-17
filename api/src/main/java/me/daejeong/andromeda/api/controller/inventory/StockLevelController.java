package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inventory.StockLevelDocs;
import me.daejeong.andromeda.api.dto.request.inventory.CreateStockLevelRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateStockLevelRequest;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelHistoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.StockLevelResponse;
import me.daejeong.andromeda.api.dto.search.StockLevelSearchCriteria;
import me.daejeong.andromeda.api.mapper.inventory.InventoryMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inventory.StockLevelService;
import org.springframework.http.ResponseEntity;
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

  private final StockLevelService stockLevelService;
  private final InventoryMapper inventoryMapper;

  /** 재고 수준 목록 조회 */
  @ApiDocs(StockLevelDocs.GetStockLevels.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<StockLevelResponse>>> getStockLevels(
      @ModelAttribute StockLevelSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = stockLevelService.getStockLevels(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toStockLevelResponseList(result));
  }

  /** 재고 수준 상세 조회 */
  @ApiDocs(StockLevelDocs.GetStockLevel.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<StockLevelResponse>> getStockLevel(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = stockLevelService.getStockLevel(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 재고 수준 생성 */
  @ApiDocs(StockLevelDocs.CreateStockLevel.class)
  @PostMapping
  public ResponseEntity<ApiBody<StockLevelResponse>> createStockLevel(
      @RequestBody @Valid CreateStockLevelRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = stockLevelService.createStockLevel(command, serviceContext);
    return ApiResponse.created(inventoryMapper.toResponse(result));
  }

  /** 재고 수준 수정 (부분 수정, history 생성) */
  @ApiDocs(StockLevelDocs.UpdateStockLevel.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<StockLevelResponse>> updateStockLevel(
      @PathVariable Long id,
      @RequestBody @Valid UpdateStockLevelRequest request,
      @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = stockLevelService.updateStockLevel(id, command, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 재고 수준 삭제 */
  @ApiDocs(StockLevelDocs.DeleteStockLevel.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteStockLevel(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    stockLevelService.deleteStockLevel(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** 재고 수준 변경 이력 조회 */
  @ApiDocs(StockLevelDocs.GetStockLevelHistory.class)
  @GetMapping("/{id}/history")
  public ResponseEntity<ApiBody<List<StockLevelHistoryResponse>>> getStockLevelHistory(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = stockLevelService.getStockLevelHistory(id, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toStockLevelHistoryResponseList(result));
  }

  /** 발주 필요 재고 수준 목록 */
  @ApiDocs(StockLevelDocs.GetReorderNeededStockLevels.class)
  @GetMapping("/reorder-needed")
  public ResponseEntity<ApiBody<List<StockLevelResponse>>> getReorderNeededStockLevels(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = stockLevelService.getReorderNeededStockLevels(pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toStockLevelResponseList(result));
  }
}
