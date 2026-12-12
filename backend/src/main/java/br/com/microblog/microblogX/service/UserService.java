package br.com.microblog.microblogX.service;

import br.com.microblog.microblogX.dto.FollowResponse;
import br.com.microblog.microblogX.dto.ProfileResponse;
import br.com.microblog.microblogX.exception.BusinessRuleException;
import br.com.microblog.microblogX.exception.ConflictException;
import br.com.microblog.microblogX.exception.ResourceNotFoundException;
import br.com.microblog.microblogX.exception.UnauthorizedException;
import br.com.microblog.microblogX.model.FollowModel;
import br.com.microblog.microblogX.model.UserModel;
import br.com.microblog.microblogX.repository.FollowRepository;
import br.com.microblog.microblogX.repository.PostRepository;
import br.com.microblog.microblogX.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private FollowRepository followRepository;
    @Autowired
    private PostRepository postRepository;

    public ProfileResponse getProfile(String username, Long currentUserId){
        UserModel alvo = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário '%s' não encontrado.".formatted(username)));


        long followers = followRepository.countByFollowing(alvo);
        long following = followRepository.countByFollower(alvo);
        long posts = postRepository.countByAuthor(alvo);

        boolean followedByCurrentUser = false;

        if (currentUserId != null && !currentUserId.equals(alvo.getId())) {
            UserModel atual = userRepository.findById(currentUserId)
                    .orElseThrow(() -> UnauthorizedException.invalidSession());
            followedByCurrentUser = followRepository.existsByFollowerAndFollowing(atual, alvo);
        }

        return new ProfileResponse(alvo.getId(), alvo.getUsername(), followers, following, posts, followedByCurrentUser);

    }

    public FollowResponse followProfile(String username, Long currentUserId){
        UserModel alvo = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário '%s' não encontrado.".formatted(username)));
        UserModel atual = userRepository.findById(currentUserId).
                orElseThrow(() -> UnauthorizedException.invalidSession());

        if(alvo.getId().equals(atual.getId())){
            throw new BusinessRuleException("Você não pode seguir a si mesmo.");
        }
        if(followRepository.existsByFollowerAndFollowing(atual, alvo)){
            throw new ConflictException("Você já segue '%s'.".formatted(username));
        }

        FollowModel follow = new FollowModel();
        follow.setFollower(atual);
        follow.setFollowing(alvo);
        followRepository.save(follow);

        long followers = followRepository.countByFollowing(alvo);

        return new FollowResponse(followers, true);

    }
    public FollowResponse unfollowProfile(String username, Long currentUserId){
        UserModel alvo = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário '%s' não encontrado.".formatted(username)));
        UserModel atual = userRepository.findById(currentUserId)
                .orElseThrow(() -> UnauthorizedException.invalidSession());
        followRepository.findByFollowerAndFollowing(atual, alvo)
                .ifPresent(followRepository::delete);

        long followers = followRepository.countByFollowing(alvo);
        return new FollowResponse(followers, false);
    }


}
