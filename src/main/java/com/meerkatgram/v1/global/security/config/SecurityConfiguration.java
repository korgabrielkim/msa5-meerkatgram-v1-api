package com.meerkatgram.v1.global.security.config;

import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Configuration // Spring boot가 `@Bean`메소드를 자동으로 관리하고 의존성 주입할 수 있도록 저장하는 클래스 레벨의 어노테이션
@EnableWebSecurity // 해당 클래스를 Spring Security로 등록해서 사용하겠다.
@EnableMethodSecurity // 메소드 레벨 권한 제어 활성화
public class SecurityConfiguration {
    @Bean // 메소드의 반환하는 객체를 Spring Boot가 Bean으로 등록해서 자동으로 관리
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, JwtProvider jwtProvider, JwtProperties jwtProperties, ObjectMapper objectMapper) {
        return httpSecurity
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 세션 비활성화
            .httpBasic(AbstractHttpConfigurer::disable) // 화면 생성 기능 비활성화
            .formLogin(AbstractHttpConfigurer::disable) // 폼 로그인 기능 비활성화
            .logout(AbstractHttpConfigurer::disable) // 기본 로그아웃 기능 비활성화
            .csrf(AbstractHttpConfigurer::disable) //CSRF 토큰 인증 비활성화
            .cors(Customizer.withDefaults()) // `corsCofigurationSource()` Bean을 적용
            // 컨트롤러에 도착하기 전에 Access Token 확인 필터를 실행
            .addFilterBefore(new JwtAuthenticationFilter(jwtProvider, jwtProperties, objectMapper), // 샐행할 필터 인스턴스
                UsernamePasswordAuthenticationFilter.class) // 해당 필터에서 생성한 인증 정보 객체의 리터럴
            .authorizeHttpRequests(request -> request.anyRequest().permitAll()) // 인증 여부와 무관하게 모든 요청 통과
            .build();
    }
//     스프링 시큐리티에서 아래의 규칙(매소드 명동 정해져 있음)으로 만들어라고 정해져 있음.

    /**
     * Cors 설정을 위한 메소드
     * - Cross Orignin에서 브라우저와 서버가 통신을 할 때, 브라우저에서 발생시키는 에러
     * - 허용할 화면의 주소는 `Application.yaml`에 `cors.allowed-origins`에 설정하고 있음.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) {
        CorsConfiguration configuration = new CorsConfiguration();
        // Cross Origin 요청을 허용할 도메인 목록을 설정하는 처리
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());
        // 허용할 Http Method 목록 설정(※ 브라우저가 실제 요청을 보내기 전에 해당 출처와 메서드 등이 허용되는지 확인하는 요청(프리플라이트),
        // 이때 OPTIONS가 확용됨. -> 서버가 살아 있는지 확인을 먼저함.
        configuration.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        // 허용할 Http Header 목록 설정(헤더에는 메타 데이터들이 설정)
        // 현업에서는 우리가 서버에 필요한 데이터들만 허용해야 하고, 실제로는 해더에는 유저가 사용하는 디바이스 정보, OS정보 등도 들어 있음.
        configuration.setAllowedHeaders(List.of("*"));
        // Credential 정보(Cookie, Authorization 해더 등) 허용 설정
        configuration.setAllowCredentials(true);

        // URL 패턴별로 CORS 설정을 맵핑할 Source 객체 생성
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 어플리케이션의 모든 경로에 대해 CORS 정책을 적용
        // *은 모든 값에 대한 것이고 /**는 경로에 대한 모든 값을 허용하겠다는 의미임.
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

}