package com.meerkatgram.v1.domain.post.controller;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.response.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.response.PostPaginationResponseDTO;
import com.meerkatgram.v1.domain.post.service.PostService;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor // private final PostService postService; → PostService를 연결하고 초기화를 해주는 것임(인스턴스는 빈이 자동으로 함)
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService; // @RequiredArgsConstructor → PostService를 연결하고 초기화를 해주는 것임(인스턴스는 빈이 자동으로 함)


    // @PreAuthorize("isAuthenticated()") // 인증(로그인)된 사람만 접근가능
    @GetMapping()
    public ResponseEntity<GlobalResponseDTO<PostPaginationResponseDTO>> index(@Valid PostIndexRequestDTO postIndexRequestDTO){
        PostPaginationResponseDTO result = postService.getPagination(postIndexRequestDTO);

        return ResponseEntity
            .status(HttpStatus.OK)
            .body(GlobalResponseDTO.success(result));
    }
    // 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
    // 게시글 상세 페이지
    // 〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓〓
    @GetMapping("/{id}")
    public ResponseEntity<GlobalResponseDTO<PostDetailResponseDTO>> show(
        @Min(value=1) @PathVariable Long id //이때 파라미-id-의 명칭은 반드시 세그먼트-{id}-의 명칭과 동일한 것으로 지정을 해야함.
    ){
        PostDetailResponseDTO result = postService.getDetail(id);
        return ResponseEntity
            .ok(GlobalResponseDTO.success(result));
    }

}
