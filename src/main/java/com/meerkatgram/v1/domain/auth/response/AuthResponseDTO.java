package com.meerkatgram.v1.domain.auth.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.response.UserResponseDTO;

public record AuthResponseDTO(
    UserResponseDTO user,
    String accessToken,
    @JsonIgnore // JSON 직렬화·역직렬화에서 특정 필드를 제외하는 어노테이션
    String refreshToken
) {
    public static AuthResponseDTO from(User user, String accessToken, String refreshToken) {
        return new AuthResponseDTO(
            UserResponseDTO.from(user),
            accessToken,
            refreshToken
        );
    }
}
