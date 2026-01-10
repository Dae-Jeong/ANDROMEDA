package me.daejeong.andromeda.api.support;

import java.util.Set;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * RequestContext 자동 주입 ArgumentResolver
 *
 * <p>@Context 어노테이션이 붙은 RequestContext 파라미터에 인증/창고 정보를 자동 주입합니다.
 *
 * <p>TODO: SecurityContext에서 인증 정보 추출 구현 필요
 */
@Component
public class RequestContextArgumentResolver implements HandlerMethodArgumentResolver {

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter.hasParameterAnnotation(Context.class)
        && parameter.getParameterType().equals(RequestContext.class);
  }

  @Override
  public Object resolveArgument(
      MethodParameter parameter,
      ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      WebDataBinderFactory binderFactory) {

    // TODO: SecurityContextHolder에서 인증 정보 추출
    // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    // CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

    // TODO: X-Warehouse-Id 헤더에서 창고 ID 추출
    // String warehouseIdHeader = webRequest.getHeader("X-Warehouse-Id");
    // Long warehouseId = warehouseIdHeader != null ? Long.parseLong(warehouseIdHeader) : null;

    // 임시 구현 - 실제 구현 시 위 TODO 참고
    Long userId = 1L;
    String username = "system";
    Long warehouseId = 1L;
    Set<String> permissions = Set.of("*");

    return new RequestContext(userId, username, warehouseId, permissions);
  }
}
