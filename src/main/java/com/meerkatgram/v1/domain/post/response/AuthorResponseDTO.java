package com.meerkatgram.v1.domain.post.response;

import com.meerkatgram.v1.domain.post.entity.Author;

public record AuthorResponseDTO(
    Long id,
    String nickname,
    String profile
) {
    public static AuthorResponseDTO from(Author author){
        // `ahthor`가 Null일 경우, 참조에러가 발생할 수 있으므로, 사전에 Null 체크를 해야함.
        if(author == null){
            return null;
        }
        return new AuthorResponseDTO(author.getId(), author.getNickname(), author.getProfile());
    }
}
