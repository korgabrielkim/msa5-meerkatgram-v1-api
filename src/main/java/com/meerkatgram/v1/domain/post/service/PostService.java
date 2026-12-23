package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import com.meerkatgram.v1.domain.post.mapper.LikeMapper;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostMapper postMapper;
    private final LikeMapper likeMapper;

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
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
//     상세페이지 정보 가지고 오기
// 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
    public PostDetailResponseDTO getDetail(Long id) {
    // 〓〓〓〓〓〓〓〓〓〓 게시글 조회 〓〓〓〓〓〓〓〓〓〓
        // Optional<T> : 값이 있을 수도 있고 없을 수도 있는 상태를 명시적으로 표현하기 위한 클래스.
        // Optional<T>.orElseThrow() : 결과가 Null일 경우 실행할 처리를 작성하는 메소드. 결과가 Null이 아닐 경우는 Optional을 벗기고 <T>의 결과를 반환함.
        PostWithAuthor post = postMapper.findWithAuthorById(id)
            .orElseThrow(()-> new BusinessException(CustomErrorCode.NOT_FOUND_RESOURCE_ERROR,"이미 삭제된 게시글"));
    // 〓〓〓〓〓〓〓〓〓〓 게시글 좋아요 갯수 조회 〓〓〓〓〓〓〓〓〓〓
        long likeCount = likeMapper.countByPostId(id);

    // TODO: 로그인한 유저가 해당 게시글을 좋아요 여부 획득 처리 구현 필요.
    boolean liked = false;

    // TODO: 코멘트 기능 추후에 시간 여유 있으면 추가할 것.

    return PostDetailResponseDTO.from(post, likeCount, liked);

    }
}
