package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import org.springframework.stereotype.Service;

@Service
public class PostService {
    public String getPagination(PostIndexRequestDTO postIndexRequestDTO){
        // page가 '0'일 경우, 첫 페이지를 반환.

        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();

        int offset = page * limit;


        return String.format("서비스: %d", postIndexRequestDTO.page());
    }
}
