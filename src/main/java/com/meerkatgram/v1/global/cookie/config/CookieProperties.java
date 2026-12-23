package com.meerkatgram.v1.global.cookie.config;

// Properties라는 이름이 붙으면 aplication.yaml을 바인딩해주는 역할이라고 보면 됨.
// 프로퍼티즈를 먼저 작업해주면, yaml에서 자동 완성이 지원됨.

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * `application.yaml`의 `cookie` 설정값을 바인딩하기 위한 작업
 * @param secure HTTPS에서만 쿠키를 전송할지 여부
 * @param refreshTokenName 리프레시 토큰 쿠키의 이름
 */
@ConfigurationProperties(prefix = "cookie")
public record CookieProperties(
    boolean secure,
    String refreshTokenName
) {

}
