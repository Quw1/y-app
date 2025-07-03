package oth.ics.wtp.ybackend.services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import oth.ics.wtp.ybackend.Roles;
import oth.ics.wtp.ybackend.dtos.CreatePostDto;
import oth.ics.wtp.ybackend.dtos.PostDto;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.entities.Follow;
import oth.ics.wtp.ybackend.entities.Post;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.FollowRepository;
import oth.ics.wtp.ybackend.repositories.LikeRepository;
import oth.ics.wtp.ybackend.repositories.PostRepository;
import oth.ics.wtp.ybackend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepo;
    private final UserRepository userRepo;
    private final LikeRepository likeRepository;
    private final FollowRepository followRepository;


//    public List<PostDto> listRecent(String currentUsername) {
//        return postRepo.findTop20ByOrderByCreatedAtDesc().stream()
//                .map(post -> toDto(post, currentUsername))
//                .toList();
//    }

    public List<PostDto> listTop(String currentUsername) {
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        Pageable limit20 = PageRequest.of(0, 20);

        List<Post> topPosts = postRepo.findTopPostsSince(threeDaysAgo, limit20);

        return topPosts.stream()
                .map(post -> toDto(post, currentUsername))
                .toList();
    }

    public PostDto create(CreatePostDto dto, String authorUsername) {
        if (dto.content() == null || dto.content().isBlank()) {
            throw ClientErrors.invalid("Post content must not be empty.");
        }

        User author = userRepo.findByUsername(authorUsername)
                .orElseThrow(() -> ClientErrors.userNotFound(authorUsername));

        LocalDateTime now = LocalDateTime.now();

        Post post = Post.builder().content(dto.content()).author(author).createdAt(now).build();
        postRepo.save(post);
        return toDto(post, authorUsername);
    }

//    public List<PostDto> findByAuthor(String username, String currentUsername) {
//        return userRepo.findByUsername(username)
//                .map(postRepo::findAllByAuthorOrderByCreatedAtDesc)
//                .orElseThrow(() -> ClientErrors.userNotFound(username))
//                .stream()
//                .map(post -> toDto(post, currentUsername))
//                .toList();
//    }

    public PostDto get(UUID postId, String currentUsername) {
        return postRepo.findById(postId)
                .map(post -> toDto(post, currentUsername))
                .orElseThrow(() -> ClientErrors.postNotFound(postId));
    }

    public void delete(UUID postId, String username) {
        User user = userRepo.findByUsername(username).orElseThrow(() -> ClientErrors.userNotFound(username));
        Post post = postRepo.findById(postId)
                .orElseThrow(() -> ClientErrors.postNotFound(postId));
        if (post.getAuthor().getUsername().equals(user.getUsername()) || user.getRoles().contains(Roles.ADMIN)) {
            postRepo.delete(post);
        } else {
            throw ClientErrors.forbidden("ADMIN");
        }
    }

    public List<PostDto> getByUser(String username, String currentUsername) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));
        return postRepo.findAllByAuthor_UsernameOrderByCreatedAtDesc(user.getUsername()).stream().limit(20)
                .map(post -> toDto(post, currentUsername))
                .toList();
    }

    public List<PostDto> getFeed(User currentUser) {
        List<Follow> follows = followRepository.findAllByFollower(currentUser);

        List<User> followedUsers = new java.util.ArrayList<>(follows.stream()
                .map(Follow::getFollowing)
                .toList());
        followedUsers.add(currentUser);

        List<Post> posts = postRepo.findAllByAuthorInOrderByCreatedAtDesc(followedUsers);

        return posts.stream()
                .limit(20)
                .map(post -> toDto(post, currentUser.getUsername()))
                .toList();
    }

    private PostDto toDto(Post post, String currentUsername) {
        boolean liked = likeRepository.existsByUser_UsernameAndPost_Id(currentUsername, post.getId());
        int likeCount = likeRepository.countByPost(post);
        Boolean currentUserFollowingAuthor = null;
        if (!currentUsername.equals(post.getAuthor().getUsername())) {
            currentUserFollowingAuthor = followRepository.existsByFollower_UsernameAndFollowing_Username(
                    currentUsername, post.getAuthor().getUsername()
            );
        }


        return new PostDto(post.getId(), post.getContent(), post.getCreatedAt(), post.getAuthor().getUsername(), liked, likeCount,
                currentUserFollowingAuthor);
    }
}
