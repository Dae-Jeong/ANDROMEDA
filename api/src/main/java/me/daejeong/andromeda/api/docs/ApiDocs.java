package me.daejeong.andromeda.api.docs;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * API 문서를 외부 클래스에서 제공받기 위한 어노테이션.
 *
 * <p>Controller 메서드에 이 어노테이션을 붙이면, 지정된 ApiDocsProvider 구현체에서 문서 정보를 가져와 Swagger에 반영합니다.
 *
 * <p>사용 예시:
 *
 * <pre>{@code
 * @ApiDocs(UserDocs.GetUsers.class)
 * @GetMapping
 * public List<UserResponse> getUsers() { ... }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ApiDocs {

  /** 문서를 제공하는 ApiDocsProvider 구현 클래스 */
  Class<? extends ApiDocsProvider> value();
}
