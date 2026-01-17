package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inventory.LotDocs;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLotRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLotRequest;
import me.daejeong.andromeda.api.dto.response.inventory.InventoryTransactionResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LotResponse;
import me.daejeong.andromeda.api.dto.search.LotSearchCriteria;
import me.daejeong.andromeda.api.mapper.inventory.InventoryMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inventory.LotService;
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
 * LOT 관리 API
 *
 * <p>LOT CRUD, LOT별 재고 및 거래 이력, 유통기한 임박 LOT 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/lots")
@RequiredArgsConstructor
public class LotController {

  private final LotService lotService;
  private final InventoryMapper inventoryMapper;

  /** LOT 목록 조회 */
  @ApiDocs(LotDocs.GetLots.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<LotResponse>>> getLots(
      @ModelAttribute LotSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.getLots(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toLotResponseList(result));
  }

  /** LOT 상세 조회 */
  @ApiDocs(LotDocs.GetLot.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<LotResponse>> getLot(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.getLot(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** LOT 생성 (입고 검수 시) */
  @ApiDocs(LotDocs.CreateLot.class)
  @PostMapping
  public ResponseEntity<ApiBody<LotResponse>> createLot(
      @RequestBody @Valid CreateLotRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.createLot(command, serviceContext);
    return ApiResponse.created(inventoryMapper.toResponse(result));
  }

  /** LOT 수정 (부분 수정) */
  @ApiDocs(LotDocs.UpdateLot.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<LotResponse>> updateLot(
      @PathVariable Long id,
      @RequestBody @Valid UpdateLotRequest request,
      @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.updateLot(id, command, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** LOT 삭제 */
  @ApiDocs(LotDocs.DeleteLot.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteLot(@PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    lotService.deleteLot(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** LOT별 재고 조회 (전체 로케이션) */
  @ApiDocs(LotDocs.GetLotInventory.class)
  @GetMapping("/{id}/inventory")
  public ResponseEntity<ApiBody<LotInventoryResponse>> getLotInventory(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.getLotInventory(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** LOT별 거래 이력 조회 */
  @ApiDocs(LotDocs.GetLotTransactions.class)
  @GetMapping("/{id}/transactions")
  public ResponseEntity<ApiBody<List<InventoryTransactionResponse>>> getLotTransactions(
      @PathVariable Long id,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.getLotTransactions(id, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toInventoryTransactionResponseList(result));
  }

  /** 유통기한 임박 LOT 목록 */
  @ApiDocs(LotDocs.GetExpiringSoonLots.class)
  @GetMapping("/expiring-soon")
  public ResponseEntity<ApiBody<List<LotResponse>>> getExpiringSoonLots(
      @ModelAttribute CursorPageRequest page, @Context RequestContext context) {
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = lotService.getExpiringSoonLots(pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toLotResponseList(result));
  }
}
