package me.daejeong.andromeda.api.config;

import java.util.List;
import lombok.RequiredArgsConstructor;
import me.daejeong.andromeda.api.support.RequestContextArgumentResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Spring MVC 설정 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

  private final RequestContextArgumentResolver requestContextArgumentResolver;

  @Override
  public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
    resolvers.add(requestContextArgumentResolver);
  }
}
