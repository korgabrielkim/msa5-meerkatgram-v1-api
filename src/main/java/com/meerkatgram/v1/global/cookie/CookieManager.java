package com.meerkatgram.v1.global.cookie;

import com.meerkatgram.v1.global.cookie.config.CookieProperties;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

// 범용 쿠키 프라이빗 설정
@Component
@RequiredArgsConstructor
public class CookieManager {
    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;

    /**
     * 리프레시 토큰 쿠키에 저장
     * @param refreshToken 저장할 리프레시 토큰
     */
    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        this.addCookie(
            response
            , cookieProperties.refreshTokenName()
            , refreshToken
            , jwtProperties.refreshTokenExpiry() / 1000 // 현재 미어캣그램의 리프레쉬토큰 유효 기간이 14일이기에 cookie의 기간도 14일로 설정. why? 쿠키의 유지기간은 반드시 필요한 기간 만큼만 유지
            , "/api/auth/reissue-token"
            );
    }

    /**
     * Request Header에서 리프레시 토큰 쿠키의 값을 추출
     * @param request
     * @return 쿠키 값(없으면 Optional.empty)
     */
    public Optional<String> getRefreshToken(HttpServletRequest request) {
        // 쿠키 존재 여부 체크
        if(request.getCookies() == null){
            return Optional.empty();
        }
        // 리프래시 토큰 추출과 동시에 리턴
        return Arrays.stream(request.getCookies()) // `Cookie[]`을 Stream으로 변경
            // 필터처리는 Cookie[] 스트림에서 쿠키명이 `리프래시토큰 쿠키명`과 일치한 cookie 객체를 찾는 처리임.
            .filter(cookie -> cookie.getName().equals(cookieProperties.refreshTokenName()))
            .findFirst()
            .map(Cookie::getValue); // 쿠키 값만 추출
    }

    /**
     * 리프래시 토큰 쿠키 제거 (주의: 쿠키를 생성할 때와 같은 쿠키명과 경로를 사용해야 제저가 된다.)
     * 제거의 원리는 기존의 쿠키를 새로운 쿠키정보로 덮어쓰기하는 것이다.
     * @param response 레스폰스 객체
     */
    public void removeRefreshToken(HttpServletResponse response) {
        this.addCookie(response, cookieProperties.refreshTokenName(),null,0,"/api/auth/reissue-token");
    }

    /**
     * 쿠키를 설정하고 Response에 추가
     * @param name 쿠키명
     * @param value 쿠키값
     * @param maxAge 쿠키 유효 시간(초 단위)
     * @param path 쿠키 전송 허가 path
     */
    private void addCookie(HttpServletResponse response, String name, String value, int maxAge, String path) {
        Cookie cookie = new Cookie(name, value); // 해당 이름과 값으로 쿠키 인스턴스 생성
        cookie.setPath(path); // 쿠키를 설정한 path에서만 보내도록 하는 설정
        cookie.setSecure(cookieProperties.secure()); // 시큐어 설정
        cookie.setHttpOnly(true); // HTTP Only 설정() -> 공격을 방어하기 위해서 반드시 true로 고정시켜 두고 사용하는게 일반적.
        cookie.setMaxAge(maxAge); // 쿠키 유효 시간 설정(초단위)

        response.addCookie(cookie);
    }
}
