package oth.ics.wtp.ybackend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.entities.Like;
import oth.ics.wtp.ybackend.entities.Post;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.LikeRepository;
import oth.ics.wtp.ybackend.repositories.PostRepository;
import oth.ics.wtp.ybackend.repositories.UserRepository;

import java.util.Objects;
import java.util.UUID;

@Service
public class LikeService {

    private final LikeRepository likeRepo;
    private final UserRepository userRepo;
    private final PostRepository postRepo;

    @Autowired
    public LikeService(LikeRepository likeRepo, UserRepository userRepo, PostRepository postRepo) {
        this.likeRepo = likeRepo;
        this.userRepo = userRepo;
        this.postRepo = postRepo;
    }

    public void likePost(UUID postId, String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));
        Post post = postRepo.findById(postId)
                .orElseThrow(() -> ClientErrors.postNotFound(postId));

        if (Objects.equals(post.getAuthor().getUsername(), username)) {
            throw ClientErrors.authorCantLikePost(username);
        }

        if (likeRepo.existsByUserAndPost(user, post)) {
            throw ClientErrors.postAlreadyLiked(username, postId);
        }

        Like like = Like.builder()
                .user(user)
                .post(post)
                .build();

        likeRepo.save(like);
    }

    public void unlikePost( UUID postId, String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));
        Post post = postRepo.findById(postId)
                .orElseThrow(() -> ClientErrors.postNotFound(postId));

        Like like = likeRepo.findByUserAndPost(user, post)
                .orElseThrow(() -> ClientErrors.likeNotFound(username, postId));

        likeRepo.delete(like);
    }
}
