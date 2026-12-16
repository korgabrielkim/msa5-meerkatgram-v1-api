package com.meerkatgram.v1.domain.auth.controller;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    // @RequestBody : json 형태로 자료를 받는 어노테이션.
    public String loing(@Valid @RequestBody LoginRequestDTO loginRequestDTO){
        authService.login(loginRequestDTO);
        return String.format("%s : %s", loginRequestDTO.email(), loginRequestDTO.password());
    }
}
