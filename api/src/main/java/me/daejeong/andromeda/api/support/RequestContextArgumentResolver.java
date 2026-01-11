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

    // Header에서 값 추출 (Mock 모드용)
    String userIdHeader = webRequest.getHeader("X-User-Id");
    String usernameHeader = webRequest.getHeader("X-Username");
    String warehouseIdHeader = webRequest.getHeader("X-Warehouse-Id");

    // 기본값 설정 (Header가 없으면 기본값 사용)
    Long userId = userIdHeader != null ? Long.parseLong(userIdHeader) : 1L;
    String username = usernameHeader != null ? usernameHeader : "system";
    Long warehouseId = warehouseIdHeader != null ? Long.parseLong(warehouseIdHeader) : 1L;
    Set<String> permissions = Set.of("*"); // Mock에서는 모든 권한

    return new RequestContext(userId, username, warehouseId, permissions);
  }
}
