package me.daejeong.andromeda.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI (Swagger) 설정 */
@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI openAPI() {
    // Security Scheme 정의 (Header 기반)
    SecurityScheme userIdScheme =
        new SecurityScheme()
            .type(SecurityScheme.Type.APIKEY)
            .in(SecurityScheme.In.HEADER)
            .name("X-User-Id")
            .description("사용자 ID (기본값: 1)");

    SecurityScheme usernameScheme =
        new SecurityScheme()
            .type(SecurityScheme.Type.APIKEY)
            .in(SecurityScheme.In.HEADER)
            .name("X-Username")
            .description("사용자명 (기본값: system)");

    SecurityScheme warehouseIdScheme =
        new SecurityScheme()
            .type(SecurityScheme.Type.APIKEY)
            .in(SecurityScheme.In.HEADER)
            .name("X-Warehouse-Id")
            .description("창고 ID (기본값: 1)");

    // 전역 Security 요구사항
    SecurityRequirement securityRequirement =
        new SecurityRequirement()
            .addList("X-User-Id")
            .addList("X-Username")
            .addList("X-Warehouse-Id");

    return new OpenAPI()
        .info(
            new Info()
                .title("ANDROMEDA WMS API")
                .description(
                    """
                    창고 관리 시스템 (Warehouse Management System) API

                    ## 인증 방법 (Mock 모드)
                    우측 상단의 **Authorize** 버튼을 클릭하여 다음 값을 설정하세요:
                    - `X-User-Id`: 사용자 ID (예: 1)
                    - `X-Username`: 사용자명 (예: admin)
                    - `X-Warehouse-Id`: 창고 ID (예: 1)

                    설정하지 않으면 기본값이 사용됩니다.
                    """)
                .version("0.1.0"))
        .components(
            new Components()
                .addSecuritySchemes("X-User-Id", userIdScheme)
                .addSecuritySchemes("X-Username", usernameScheme)
                .addSecuritySchemes("X-Warehouse-Id", warehouseIdScheme))
        .addSecurityItem(securityRequirement);
  }
}
