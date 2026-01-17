package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.docs.ApiDocs;
import me.daejeong.andromeda.api.docs.inventory.LocationDocs;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLocationRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLocationRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.search.LocationSearchCriteria;
import me.daejeong.andromeda.api.mapper.inventory.InventoryMapper;
import me.daejeong.andromeda.api.support.Context;
import me.daejeong.andromeda.api.support.CursorPageRequest;
import me.daejeong.andromeda.api.support.RequestContext;
import me.daejeong.andromeda.api.support.response.ApiResponse;
import me.daejeong.andromeda.common.response.ApiBody;
import me.daejeong.andromeda.common.service.inventory.LocationService;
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
 * 로케이션 관리 API
 *
 * <p>로케이션 CRUD, 로케이션별 재고 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class LocationController {

  private final LocationService locationService;
  private final InventoryMapper inventoryMapper;

  /** 로케이션 목록 조회 (filter by warehouse) */
  @ApiDocs(LocationDocs.GetLocations.class)
  @GetMapping
  public ResponseEntity<ApiBody<List<LocationResponse>>> getLocations(
      @ModelAttribute LocationSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    var condition = inventoryMapper.toCondition(criteria);
    var pageRequest = inventoryMapper.toPageRequest(page);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = locationService.getLocations(condition, pageRequest, serviceContext);
    return ApiResponse.ok(inventoryMapper.toLocationResponseList(result));
  }

  /** 로케이션 상세 조회 */
  @ApiDocs(LocationDocs.GetLocation.class)
  @GetMapping("/{id}")
  public ResponseEntity<ApiBody<LocationResponse>> getLocation(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = locationService.getLocation(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 로케이션 생성 */
  @ApiDocs(LocationDocs.CreateLocation.class)
  @PostMapping
  public ResponseEntity<ApiBody<LocationResponse>> createLocation(
      @RequestBody @Valid CreateLocationRequest request, @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = locationService.createLocation(command, serviceContext);
    return ApiResponse.created(inventoryMapper.toResponse(result));
  }

  /** 로케이션 수정 (부분 수정) */
  @ApiDocs(LocationDocs.UpdateLocation.class)
  @PatchMapping("/{id}")
  public ResponseEntity<ApiBody<LocationResponse>> updateLocation(
      @PathVariable Long id,
      @RequestBody @Valid UpdateLocationRequest request,
      @Context RequestContext context) {
    var command = inventoryMapper.toCommand(request);
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = locationService.updateLocation(id, command, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }

  /** 로케이션 삭제 */
  @ApiDocs(LocationDocs.DeleteLocation.class)
  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteLocation(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    locationService.deleteLocation(id, serviceContext);
    return ApiResponse.noContent();
  }

  /** 로케이션별 재고 조회 (FIFO 정렬) */
  @ApiDocs(LocationDocs.GetLocationInventory.class)
  @GetMapping("/{id}/inventory")
  public ResponseEntity<ApiBody<LocationInventoryResponse>> getLocationInventory(
      @PathVariable Long id, @Context RequestContext context) {
    var serviceContext = inventoryMapper.toServiceContext(context);
    var result = locationService.getLocationInventory(id, serviceContext);
    return ApiResponse.ok(inventoryMapper.toResponse(result));
  }
}
