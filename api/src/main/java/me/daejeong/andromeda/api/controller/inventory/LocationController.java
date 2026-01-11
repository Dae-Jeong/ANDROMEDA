package me.daejeong.andromeda.api.controller.inventory;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.dto.request.inventory.CreateLocationRequest;
import me.daejeong.andromeda.api.dto.request.inventory.UpdateLocationRequest;
import me.daejeong.andromeda.api.dto.response.inventory.LocationInventoryResponse;
import me.daejeong.andromeda.api.dto.response.inventory.LocationResponse;
import me.daejeong.andromeda.api.dto.search.LocationSearchCriteria;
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
 * 로케이션 관리 API
 *
 * <p>로케이션 CRUD, 로케이션별 재고 조회 기능을 제공합니다.
 */
@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
public class LocationController {

  // private final LocationService locationService;

  /** 로케이션 목록 조회 (filter by warehouse) */
  @GetMapping
  public ApiResponse<List<LocationResponse>> getLocations(
      @ModelAttribute LocationSearchCriteria criteria,
      @ModelAttribute CursorPageRequest page,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("LocationService 구현 필요");
  }

  /** 로케이션 상세 조회 */
  @GetMapping("/{id}")
  public ApiResponse<LocationResponse> getLocation(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("LocationService 구현 필요");
  }

  /** 로케이션 생성 */
  @PostMapping
  public ApiResponse<LocationResponse> createLocation(
      @RequestBody @Valid CreateLocationRequest request, @Context RequestContext context) {
    throw new UnsupportedOperationException("LocationService 구현 필요");
  }

  /** 로케이션 수정 (부분 수정) */
  @PatchMapping("/{id}")
  public ApiResponse<LocationResponse> updateLocation(
      @PathVariable Long id,
      @RequestBody @Valid UpdateLocationRequest request,
      @Context RequestContext context) {
    throw new UnsupportedOperationException("LocationService 구현 필요");
  }

  /** 로케이션 삭제 */
  @DeleteMapping("/{id}")
  public ApiResponse<Void> deleteLocation(@PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("LocationService 구현 필요");
  }

  /** 로케이션별 재고 조회 (FIFO 정렬) */
  @GetMapping("/{id}/inventory")
  public ApiResponse<LocationInventoryResponse> getLocationInventory(
      @PathVariable Long id, @Context RequestContext context) {
    throw new UnsupportedOperationException("LocationService 구현 필요");
  }
}
