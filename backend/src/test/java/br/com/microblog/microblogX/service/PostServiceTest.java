package br.com.microblog.microblogX.service;


import br.com.microblog.microblogX.dto.LikeResponse;
import br.com.microblog.microblogX.dto.PagedResponse;
import br.com.microblog.microblogX.dto.PostRequest;
import br.com.microblog.microblogX.dto.PostResponse;
import br.com.microblog.microblogX.model.LikeModel;
import br.com.microblog.microblogX.model.PostModel;
import br.com.microblog.microblogX.model.UserModel;
import br.com.microblog.microblogX.repository.LikeRepository;
import br.com.microblog.microblogX.repository.PostRepository;
import br.com.microblog.microblogX.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import br.com.microblog.microblogX.exception.ConflictException;
import br.com.microblog.microblogX.exception.UnauthorizedException;
import org.springframework.http.HttpStatus;

import java.util.List;

import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock
    private PostRepository postRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private LikeRepository likeRepository;
    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("Deve criar e retornar o post com sucesso")
    void createSuccess() {
        String username = "fulano";
        Long userId = 1L;
        PostRequest req = new PostRequest("Teste de conteudo");

        UserModel author = new UserModel();
        author.setId(userId);
        author.setUsername(username);

        PostModel savedPost = new PostModel();
        savedPost.setId(10L);
        savedPost.setAuthor(author);
        savedPost.setContent(req.content());


        when(userRepository.findById(userId)).thenReturn(Optional.of(author));
        when(postRepository.save(any())).thenReturn(savedPost);

        PostResponse res = postService.create(userId, req);

        Assertions.assertNotNull(res);
        verify(userRepository).findById(userId);
        verify(postRepository).save(any());
    }
    @Test
    @DisplayName("Deve lançar falha se o usuário não existir")
    void createFail(){
        Long userId = 99L;
        PostRequest request = new PostRequest("Meu primeiro post");

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        Assertions.assertThrows(UnauthorizedException.class, () -> {
            postService.create(userId, request);
        });

        verify(userRepository).findById(userId);
        verify(postRepository, never()).save(any());
    }

    private UserModel user(Long id, String username) {
        UserModel u = new UserModel();
        u.setId(id);
        u.setUsername(username);
        return u;
    }

    private PostModel post(Long id, UserModel author) {
        PostModel p = new PostModel();
        p.setId(id);
        p.setAuthor(author);
        p.setContent("conteudo");
        return p;
    }

    @Test
    @DisplayName("Feed deve trazer contagem de likes e likedByCurrentUser do usuário logado")
    void feedWithLikesForLoggedUser() {
        Pageable pageable = PageRequest.of(0, 20);
        PostModel p = post(10L, user(1L, "fulano"));

        when(postRepository.findAllByOrderByCreatedAtDesc(pageable)).thenReturn(new PageImpl<>(List.of(p), pageable, 1));
        when(likeRepository.countByPost(p)).thenReturn(3L);
        when(likeRepository.existsByUserIdAndPostId(2L, 10L)).thenReturn(true);

        PagedResponse<PostResponse> res = postService.feed(pageable, 2L);

        PostResponse first = res.content().get(0);
        Assertions.assertEquals(3L, first.likesCount());
        Assertions.assertTrue(first.likedByCurrentUser());
    }

    @Test
    @DisplayName("Feed anônimo deve trazer likedByCurrentUser=false sem consultar o like do usuário")
    void feedAnonymous() {
        Pageable pageable = PageRequest.of(0, 20);
        PostModel p = post(10L, user(1L, "fulano"));

        when(postRepository.findAllByOrderByCreatedAtDesc(pageable)).thenReturn(new PageImpl<>(List.of(p), pageable, 1));
        when(likeRepository.countByPost(p)).thenReturn(5L);

        PagedResponse<PostResponse> res = postService.feed(pageable, null);

        PostResponse first = res.content().get(0);
        Assertions.assertEquals(5L, first.likesCount());
        Assertions.assertFalse(first.likedByCurrentUser());
        verify(likeRepository, never()).existsByUserIdAndPostId(any(), any());
    }

    @Test
    @DisplayName("Like deve salvar e retornar a contagem atualizada")
    void likeSuccess() {
        UserModel u = user(2L, "ciclano");
        PostModel p = post(10L, user(1L, "fulano"));

        when(postRepository.findById(10L)).thenReturn(Optional.of(p));
        when(userRepository.findById(2L)).thenReturn(Optional.of(u));
        when(likeRepository.existsByUserAndPost(u, p)).thenReturn(false);
        when(likeRepository.countByPost(p)).thenReturn(1L);

        LikeResponse res = postService.likePost(10L, 2L);

        Assertions.assertEquals(1L, res.likesCount());
        Assertions.assertTrue(res.likedByCurrentUser());
        verify(likeRepository).save(any(LikeModel.class));
    }

    @Test
    @DisplayName("Like duplicado deve retornar 409")
    void likeDuplicate() {
        UserModel u = user(2L, "ciclano");
        PostModel p = post(10L, user(1L, "fulano"));

        when(postRepository.findById(10L)).thenReturn(Optional.of(p));
        when(userRepository.findById(2L)).thenReturn(Optional.of(u));
        when(likeRepository.existsByUserAndPost(u, p)).thenReturn(true);

        ConflictException ex = Assertions.assertThrows(ConflictException.class, () -> postService.likePost(10L, 2L));
        Assertions.assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(likeRepository, never()).save(any());
    }

    @Test
    @DisplayName("Unlike deve remover o like e retornar likedByCurrentUser=false")
    void unlikeSuccess() {
        UserModel u = user(2L, "ciclano");
        PostModel p = post(10L, user(1L, "fulano"));
        LikeModel like = new LikeModel();

        when(userRepository.findById(2L)).thenReturn(Optional.of(u));
        when(postRepository.findById(10L)).thenReturn(Optional.of(p));
        when(likeRepository.findByUserAndPost(u, p)).thenReturn(Optional.of(like));
        when(likeRepository.countByPost(p)).thenReturn(0L);

        LikeResponse res = postService.unlikePost(10L, 2L);

        Assertions.assertEquals(0L, res.likesCount());
        Assertions.assertFalse(res.likedByCurrentUser());
        verify(likeRepository).delete(like);
    }

    @Test
    @DisplayName("Apagar post deve apagar os likes dele antes")
    void deleteRemovesLikes() {
        PostModel p = post(10L, user(1L, "fulano"));
        List<LikeModel> likes = List.of(new LikeModel());
        when(postRepository.findById(10L)).thenReturn(Optional.of(p));
        when(likeRepository.findByPost(p)).thenReturn(likes);

        postService.delete(10L, 1L);

        verify(likeRepository).deleteAll(likes);
        verify(postRepository).delete(p);
    }
}
