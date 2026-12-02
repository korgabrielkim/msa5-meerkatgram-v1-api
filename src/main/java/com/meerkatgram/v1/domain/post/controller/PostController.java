package com.meerkatgram.v1.domain.post.controller;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor // private final PostService postService; → PostService를 연결하고 초기화를 해주는 것임(인스턴스는 빈이 자동으로 함)
@RequestMapping("/api/posts")
public class PostController {
    private final PostService postService; // @RequiredArgsConstructor → PostService를 연결하고 초기화를 해주는 것임(인스턴스는 빈이 자동으로 함)

    @GetMapping()
    public String index(@Valid PostIndexRequestDTO postIndexRequestDTO){

        return postService.getPagination(postIndexRequestDTO);
    }
}
