package br.com.microblog.microblogX.controller;

import br.com.microblog.microblogX.dto.LikeResponse;
import br.com.microblog.microblogX.dto.PagedResponse;
import br.com.microblog.microblogX.service.PostService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import br.com.microblog.microblogX.dto.PostRequest;
import br.com.microblog.microblogX.dto.PostResponse;
import br.com.microblog.microblogX.security.JWTUserData;
import jakarta.validation.Valid;


@RestController
@RequestMapping ("/api/posts")
public class PostController {
    private final PostService postService;

    PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public ResponseEntity<PostResponse> create(@AuthenticationPrincipal JWTUserData user, @Valid @RequestBody PostRequest request){
         return ResponseEntity.status(HttpStatus.CREATED).body(postService.create(user.userId(), request));
    }
    @GetMapping
    public PagedResponse<PostResponse> feed(@AuthenticationPrincipal JWTUserData user, @PageableDefault(size = 20)Pageable pageable){
        Long currentUserId = (user != null)? user.userId():null;
        return postService.feed(pageable, currentUserId);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal JWTUserData user){
        postService.delete(id, user.userId());
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/feed")
    public PagedResponse<PostResponse> feedForUser(@AuthenticationPrincipal JWTUserData user, @PageableDefault(size = 20) Pageable pageable){
        return postService.findFeedForUser(user.userId(), pageable);
    }
    @PostMapping("/{id}/like")
    public ResponseEntity<LikeResponse> likePost(@PathVariable Long id, @AuthenticationPrincipal JWTUserData user){
        return ResponseEntity.ok(postService.likePost(id,user.userId()));
    }
    @DeleteMapping("/{id}/like")
    public ResponseEntity<LikeResponse> unlikePost(@PathVariable Long id, @AuthenticationPrincipal JWTUserData user){
        return ResponseEntity.ok(postService.unlikePost(id, user.userId()));
    }
}
