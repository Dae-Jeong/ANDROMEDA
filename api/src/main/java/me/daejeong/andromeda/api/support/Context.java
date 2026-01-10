package me.daejeong.andromeda.api.support;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * RequestContext 자동 주입 어노테이션
 *
 * <p>Controller 메서드 파라미터에 사용하면 RequestContextArgumentResolver가 RequestContext를 자동으로 주입합니다.
 *
 * <pre>{@code
 * @GetMapping
 * public ApiResponse<UserResponse> getUser(@Context RequestContext context) {
 *     // context.userId(), context.warehouseId() 등 사용
 * }
 * }</pre>
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface Context {}
