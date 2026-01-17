package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inventory.InventoryDocs;
import me.daejeong.andromeda.api.dto.request.inventory.AdjustInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.MoveInventoryRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReleaseReserveRequest;
import me.daejeong.andromeda.api.dto.request.inventory.ReserveInventoryRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.search.InventorySearchCriteria;
import me.daejeong.andromeda.api.mapper.inventory.InventoryMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inventory.InventoryService;
import org.springframework.http.ResponseEntity;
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

  private final InventoryService inventoryService;
  private final InventoryMapper inventoryMapper;

  /** 재고 목록 조회 */
  @ApiDocs(InventoryDocs.GetInventory.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<InventoryResponse>>> getInventory(
      @ModelAttribute InventorySearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.getInventory(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryResponseList(result));
  }

  /** 재고 상세 조회 */
  @ApiDocs(InventoryDocs.GetInventoryById.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<InventoryResponse>> getInventoryById(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.getInventoryById(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 재고 조정 (수량 보정) */
  @ApiDocs(InventoryDocs.AdjustInventory.class)
  @PostMapping("/adjust")
  public ResponseEntity<ApiBody<InventoryTransactionResponse>> adjustInventory(
      @RequestBody @Valid AdjustInventoryRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.adjustInventory(command, serviceContext);
    return ApiResponse.created(inventoryMapper.toResponse(result));
  }

  /** 재고 이동 (로케이션 간 이동) */
  @ApiDocs(InventoryDocs.MoveInventory.class)
  @PostMapping("/move")
  public ResponseEntity<ApiBody<InventoryTransactionResponse>> moveInventory(
      @RequestBody @Valid MoveInventoryRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.moveInventory(command, serviceContext);
    return ApiResponse.created(inventoryMapper.toResponse(result));
  }

  /** 재고 예약 (피킹 전) */
  @ApiDocs(InventoryDocs.ReserveInventory.class)
  @PostMapping("/reserve")
  public ResponseEntity<ApiBody<InventoryResponse>> reserveInventory(
      @RequestBody @Valid ReserveInventoryRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.reserveInventory(command, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 재고 예약 해제 */
  @ApiDocs(InventoryDocs.ReleaseReserve.class)
  @PostMapping("/release-reserve")
  public ResponseEntity<ApiBody<InventoryResponse>> releaseReserve(
      @RequestBody @Valid ReleaseReserveRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.releaseReserve(command, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 가용 재고 조회 (available_quantity > 0) */
  @ApiDocs(InventoryDocs.GetAvailableInventory.class)
  @GetMapping("/available")
  public ResponseEntity<ApiBody<List<InventoryResponse>>> getAvailableInventory(
      @ModelAttribute InventorySearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.getAvailableInventory(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryResponseList(result));
  }

  /** 재고 부족 목록 (available <= reorder_point) */
  @ApiDocs(InventoryDocs.GetLowStockInventory.class)
  @GetMapping("/low-stock")
  public ResponseEntity<ApiBody<List<InventoryResponse>>> getLowStockInventory(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = inventoryService.getLowStockInventory(pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryResponseList(result));
  }
}
