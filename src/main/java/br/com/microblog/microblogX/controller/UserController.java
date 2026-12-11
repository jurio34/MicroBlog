package br.com.microblog.microblogX.controller;

import br.com.microblog.microblogX.dto.FollowResponse;
import br.com.microblog.microblogX.dto.PagedResponse;
import br.com.microblog.microblogX.dto.PostResponse;
import br.com.microblog.microblogX.dto.ProfileResponse;
import br.com.microblog.microblogX.security.JWTUserData;
import br.com.microblog.microblogX.service.PostService;
import br.com.microblog.microblogX.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private PostService postService;

    @GetMapping("/{username}")
    public ResponseEntity<ProfileResponse> loadProfile(@PathVariable String username, @AuthenticationPrincipal JWTUserData user){
        Long currentUserId = (user != null) ? user.userId() : null;
        return ResponseEntity.ok(userService.getProfile(username, currentUserId));
    }
    @PostMapping("/{username}/follow")
    public ResponseEntity<FollowResponse> follow(@PathVariable String username, @AuthenticationPrincipal JWTUserData user){
        return ResponseEntity.ok(userService.followProfile(username, user.userId()));
    }
    @DeleteMapping("/{username}/follow")
    public ResponseEntity<FollowResponse> unfollow(@PathVariable String username, @AuthenticationPrincipal JWTUserData user){
        return ResponseEntity.ok(userService.unfollowProfile(username,user.userId()));
    }
    @GetMapping("/{username}/posts")
    public PagedResponse<PostResponse> loadUserPost(@AuthenticationPrincipal JWTUserData user, @PathVariable String username, @PageableDefault(size = 20) Pageable pageable){
        Long currentUserId = (user != null)? user.userId():null;
        return postService.postsByUsername(username, pageable, currentUserId);
    }
}
