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
        // PostPaginationResponseDTO postPaginationResponseDTO = new PostPaginationResponseDTO(pagination, page, hasNext);

        // Static 매소드는 return 다음에 객체명을 적으면 바로 사용할 수 있음.

        // List.subList(fromIdx, toIdx) : 해당 리스트의 fromIdx부터 toidx 앞까지 잘라서 반환하는 메소드
        // 만약 없는 인텍스를 전달해 주면, 예외(Exception)가 발생함!
        // 그래서 마지막 페이지 일 경우에는 sublist()를 하지 않고, DB 조회 결과를 그대로 사용할 수 있도록 아래의 방식으로 코딩을 함.
        return PostPaginationResponseDTO.from(
            hasNext ? pagination.subList(0, limit) : pagination,
            page,
            hasNext);

        // return PostPaginationResponseDTO.from(pagination.subList(0,pagination.size() < limit ? pagination.size() : limit), page, hasNext);
        // return PostPaginationResponseDTO.from(pagination.subList(0, Math.min(pagination.size(), limit)), page, hasNext);

    }
}
