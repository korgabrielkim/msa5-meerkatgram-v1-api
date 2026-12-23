package com.meerkatgram.v1.global.security.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 회원의 가입 경로로 설정하기 위한 enum
 */
@Getter
@RequiredArgsConstructor
public enum ProviderPolicy {
    NONE("NONE"),
    KAKAO("KAKAO"),
    GOOGLE("GOOGLE")
    ;
    private final String provider;

    // @RequiredArgsConstructor의 사용함으로써 생략 가능.
    // ProviderPolicy(String provider){
    //     this.provider = provider;
    // }
}