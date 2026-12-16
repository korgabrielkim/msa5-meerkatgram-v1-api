package com.meerkatgram.v1.global.security.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 회원의 권한 관련 설정
 */
@Getter
@RequiredArgsConstructor
public enum RolePolicy {
    NORMAL("NORMAL"),
    SUPER("SUPER")
    ;

    private final String role;
}
