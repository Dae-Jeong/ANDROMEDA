package me.daejeong.andromeda.api.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * HTTP 요청/응답을 로깅하는 필터.
 *
 * <p>요청 시작 시 MDC에 요청 정보를 설정하고, 요청 완료 시 응답 정보와 처리 시간을 로깅합니다.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LoggingFilter extends OncePerRequestFilter {

  private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

  private static final String MDC_KEY_PATH = "path";
  private static final String MDC_KEY_METHOD = "method";
  private static final String MDC_KEY_IP = "ip";

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    long startTime = System.currentTimeMillis();

    String path = request.getRequestURI();
    String method = request.getMethod();
    String ip = getClientIp(request);

    MDC.put(MDC_KEY_PATH, path);
    MDC.put(MDC_KEY_METHOD, method);
    MDC.put(MDC_KEY_IP, ip);

    try {
      filterChain.doFilter(request, response);
    } finally {
      long duration = System.currentTimeMillis() - startTime;
      int status = response.getStatus();

      log.info("HTTP {} {} - {} ({}ms)", method, path, status, duration);

      MDC.remove(MDC_KEY_PATH);
      MDC.remove(MDC_KEY_METHOD);
      MDC.remove(MDC_KEY_IP);
    }
  }

  private String getClientIp(HttpServletRequest request) {
    String xForwardedFor = request.getHeader("X-Forwarded-For");
    if (xForwardedFor != null && !xForwardedFor.isBlank()) {
      return xForwardedFor.split(",")[0].trim();
    }
    return request.getRemoteAddr();
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return path.startsWith("/actuator") || path.equals("/health") || path.equals("/favicon.ico");
  }
}
