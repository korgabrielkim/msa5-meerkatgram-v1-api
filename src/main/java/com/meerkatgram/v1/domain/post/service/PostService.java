package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;

    // @RequiredArgsConstructor을 사용하지 않을 때의 방법
    // public PostService (PostMapper postMapper){
    //     this.postMapper = postMapper;
    // }

    public PostPaginationResponseDTO getPagination(PostIndexRequestDTO postIndexRequestDTO){
        // page가 '0'일 경우, 첫 페이지를 반환.

        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();

        int offset = page * limit;

        // 다음페이지 여부 확인을 위해 'limit + 1'해서 조회
        // 조회 결과의 갯수가 limit 보다 클 경우, 다음 페이지 정보가 있다.)
        List<Post> pagination = postMapper.pagination(offset,limit+1);
        boolean hasNext = pagination.size() > limit;

        // 정적 팩토리 메서드를 이용하지 않았을 때 방법.
        PostPaginationResponseDTO postPaginationResponseDTO = new PostPaginationResponseDTO(pagination, page, hasNext);

        return postPaginationResponseDTO;
    }
}
