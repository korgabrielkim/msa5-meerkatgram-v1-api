package com.meerkatgram.v1.global.security.filter;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import com.meerkatgram.v1.global.security.jwt.JwtPayloadDTO;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Access Token을 검증하고 인증 정보를 SecurityContext에 저장하는 필터
 * - 토큰이 없으면 비인증 상태로 통과 (접근 제어 컨트롤러의 `@PreAuthorize`에서 처리)
 * - 토큰이 유효하지 않으면 401 응답
 */
// 로그 찍을 때 사용하는 어노테이션
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtProvider jwtProvider;
    private final JwtProperties jwtProperties;
    private final ObjectMapper objectMapper;

    /**
     * 요청마다 딱 한번 실행되는 메소드
     * 실제 필터에서 실행해야할 로직을 작성
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain)
        throws ServletException, IOException {
        // 해더에서 Access Token 추출
        Optional<String> accessToken = this.extractAccessTokenFromRequestHeader(request);

        if(accessToken.isPresent()){
            try{
                // Access Token 검증 및 payload 추출
                JwtPayloadDTO jwtPayloadDTO = jwtProvider.extractAccessTokenClaims(accessToken.get());

                // 인증 정보 생성 (회원PK, 비밀번호X, 권한)
                // - Controller에서 'autoentication.getName()'을 통해서 회원 PK 획득 (String.valueOf(jwtPayloadDTO.userId())) 가능
                // - `hasRole('SUPER')`를 통해 권한을 획득 가능
                Authentication authentication = new UsernamePasswordAuthenticationToken(
                    String.valueOf(jwtPayloadDTO.userId()), // 인증 정보를 찾을 수 있는 값
                    null, // 인증 정보에 접근할 때 비밀번호 (null 이란 것은 비번을 사용하지 않는다는 의미)
                    List.of(new SimpleGrantedAuthority("ROLE_" + jwtPayloadDTO.role())) // 권한 정보를 넣을 때 사용
                    // 스프링 시큐리티에서 role로 인식 시키기 위한 규칙 : 접두사로 ROLE_로 시작해야 함.
                );

                // Spring Security Context에 생성한 인증 정보 저장
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (BusinessException e) {
                log.debug(e.getMessage(),e);
                this.writeErrorResponse(response, e.getCustomErrorCode());
                return;
            }
        }

        // 다음 필터 처리로 이어져 가라는 코드 (jwt 필터 처리의 마지막은 항상 아래 코드)
        filterChain.doFilter(request, response);
    }

    /**
     * Request Header에서 `Authorization: Bearer {토큰}` 형식에서 토큰 값만 추출하는 처리.
     */
    private Optional<String> extractAccessTokenFromRequestHeader(HttpServletRequest request) {
        // Header에서 `Authorization`의 값을 획득
        String bearerToken = request.getHeader(jwtProperties.headerKey());

        // Header에 `Authorization`이 셋팅 되어 있지 않거나, 토큰의 값이 `Bearer`로 시작하지 않을 경우, 빈 Optional을 반환.
        if(bearerToken == null || !bearerToken.startsWith(jwtProperties.scheme())) {
            return Optional.empty();
        }
        // "Bearer 34y34ysklajflkashfjfasdlksafdjlsfdajlfsdla"
            return Optional.of(bearerToken.substring(jwtProperties.scheme().length()).trim());
    }

    /**
     * 오류 응답을 직접 작성하는 이유
     * - 필터에서는 컨트롤러 보다 앞서 처리되는 영역이라서 `GlobalExceptionHandler`가 작동(처리) 될 수 없음.
     * - GlobalExceptionhandler는 MVC 단계에서 사용이 가능함.
     */
    private void writeErrorResponse(HttpServletResponse response, CustomErrorCode customErrorCode) throws IOException{
        response.setStatus(customErrorCode.getHttpStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8);
        response.getWriter().write(objectMapper.writeValueAsString(GlobalResponseDTO.error(customErrorCode)));
    }

}
