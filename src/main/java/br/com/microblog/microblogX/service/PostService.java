package br.com.microblog.microblogX.service;

import br.com.microblog.microblogX.dto.*;
import br.com.microblog.microblogX.model.LikeModel;
import br.com.microblog.microblogX.repository.LikeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import br.com.microblog.microblogX.model.PostModel;
import br.com.microblog.microblogX.model.UserModel;
import br.com.microblog.microblogX.repository.PostRepository;
import br.com.microblog.microblogX.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LikeRepository likeRepository;

    public PostResponse create(Long userId, PostRequest request){
        UserModel author = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "usuário não encontrado"));
        PostModel post = new PostModel();
        post.setAuthor(author);
        post.setContent(request.content());

        PostModel saved = postRepository.save(post);
        return toResponse(saved, userId);
    }

    private PostResponse toResponse(PostModel post, Long currentUserId) {
        return new PostResponse(
                post.getId(),
                post.getContent(),
                post.getCreatedAt(),
                new AuthorResponse(post.getAuthor().getId(), post.getAuthor().getUsername()),
                likeRepository.countByPost(post),
                currentUserId != null && likeRepository.existsByUserIdAndPostId(currentUserId, post.getId()));
    }
    public PagedResponse<PostResponse> feed(Pageable pageable, Long currentUserId){
        Page<PostModel> posts = postRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PagedResponse.from(posts.map(post -> toResponse(post, currentUserId)));
    }
    @Transactional
    public void delete(Long postId, Long userId){
        PostModel post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "post não encontrado"));

        if(!post.getAuthor().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode apagar este post");
        }
        likeRepository.deleteAll(likeRepository.findByPost(post));
        postRepository.delete(post);
    }
    public PagedResponse<PostResponse> postsByUsername(String username, Pageable pageable, Long currentUserId) {
        UserModel author = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "usuário não encontrado"));
        Page<PostModel> posts = postRepository.findByAuthorOrderByCreatedAtDesc(author, pageable);
        return PagedResponse.from(posts.map(post -> toResponse(post, currentUserId)));
    }
    public PagedResponse<PostResponse> findFeedForUser(Long userId, Pageable pageable){
        Page<PostModel> posts = postRepository.findFeedForUser(userId, pageable);
        return PagedResponse.from(posts.map(post -> toResponse(post, userId)));
    }
    public LikeResponse likePost(Long postId, Long currentUserId){
        PostModel post = postRepository.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "post não encontrado"));
        UserModel user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "sessão inválida"));

        if(likeRepository.existsByUserAndPost(user, post)){
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        LikeModel postLiked = new LikeModel();
        postLiked.setUser(user);
        postLiked.setPost(post);

        likeRepository.save(postLiked);
        return new LikeResponse(likeRepository.countByPost(post), true);
    }
    public LikeResponse unlikePost(Long postId,Long currentUserId){
        UserModel user = userRepository.findById(currentUserId).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED ,"sessão inválida"));
        PostModel post = postRepository.findById(postId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "post não encontrado"));

        likeRepository.findByUserAndPost(user, post).ifPresent(likeRepository::delete);
        return new LikeResponse(likeRepository.countByPost(post), false);
    }

}



