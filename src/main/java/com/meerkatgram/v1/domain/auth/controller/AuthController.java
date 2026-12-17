package com.meerkatgram.v1.domain.auth.controller;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import com.meerkatgram.v1.global.cookie.CookieManager;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
}
