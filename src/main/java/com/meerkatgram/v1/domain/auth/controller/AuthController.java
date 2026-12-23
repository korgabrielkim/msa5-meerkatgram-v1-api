package com.meerkatgram.v1.domain.auth.controller;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import com.meerkatgram.v1.global.cookie.CookieManager;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// 쿠키 세팅은 컨트롤러의 역할임(레스폰스 할때 어떻게 해라라는 의미이기에)

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final CookieManager cookieManager;

    @PostMapping("/login")
    // @RequestBody : json 형태로 자료를 받는 어노테이션.
    public ResponseEntity<GlobalResponseDTO<AuthResponseDTO>> loing(@Valid @RequestBody LoginRequestDTO loginRequestDTO, HttpServletResponse response) {
        authService.login(loginRequestDTO);

        AuthResponseDTO result = authService.login(loginRequestDTO);

        cookieManager.setRefreshTokenCookie(response, result.refreshToken());

        return ResponseEntity.ok(GlobalResponseDTO.success(result));
    }

    @PostMapping("/reissue-token")
    public ResponseEntity<GlobalResponseDTO<AuthResponseDTO>> reissue(
        HttpServletRequest request,
        HttpServletResponse response
    ){
        // 쿠기에서 리프래쉬 토큰 획득
        String refreshToken = cookieManager.getRefreshToken(request)
            .orElseThrow(()-> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "리프래시 토큰 없음"));

        // 서비스 호출
        AuthResponseDTO result = authService.reissue(refreshToken);

        // 리프래시 토큰 쿠기에 저장 처리
        cookieManager.setRefreshTokenCookie(response, result.refreshToken());

        return ResponseEntity.ok(GlobalResponseDTO.success(result));
    }

// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓 로그아웃 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
    @PreAuthorize("isAuthenticated()") // 로그인 한 요청만 통과
    @PostMapping("/logout")
    public ResponseEntity<GlobalResponseDTO<Void>> logout(
        Authentication authentication // Spring Security에서 생성한 인증 정보 객체.
        , HttpServletResponse response
    ){
        // 인증 정보 객체에서 userId를 획득하는 방법.
        long userId = Long.parseLong(authentication.getName());

        // 로그아웃 처리 서비스 호출
        authService.logout(userId);

        // Cookie에 저정한 리프래시 토큰 파기
        cookieManager.removeRefreshToken(response);

        return ResponseEntity.ok(GlobalResponseDTO.success());
    }
}
