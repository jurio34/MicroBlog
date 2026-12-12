package br.com.microblog.microblogX.repository;

import br.com.microblog.microblogX.model.LikeModel;
import br.com.microblog.microblogX.model.PostModel;
import br.com.microblog.microblogX.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LikeRepository extends JpaRepository<LikeModel, Long> {
    boolean existsByUserAndPost(UserModel user, PostModel post);
    Optional<LikeModel> findByUserAndPost(UserModel user, PostModel post);
    long countByPost(PostModel post);
    boolean existsByUserIdAndPostId(Long userId, Long postId);
    List<LikeModel> findByPost(PostModel post);
}
