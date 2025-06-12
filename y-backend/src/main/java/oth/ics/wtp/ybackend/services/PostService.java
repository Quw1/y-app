package oth.ics.wtp.ybackend.services;

import oth.ics.wtp.ybackend.Roles;
import oth.ics.wtp.ybackend.dtos.CreatePostDto;
import oth.ics.wtp.ybackend.dtos.PostDto;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.entities.Post;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.PostRepository;
import oth.ics.wtp.ybackend.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PostService {

    private final PostRepository postRepo;
    private final UserRepository userRepo;

    @Autowired
    public PostService(PostRepository postRepo, UserRepository userRepo) {
        this.postRepo = postRepo;
        this.userRepo = userRepo;
    }

    public List<PostDto> listRecent() {
        return postRepo.findTop20ByOrderByCreatedAtDesc().stream()
                .map(this::toDto)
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
        return toDto(post);
    }

    public List<PostDto> findByAuthor(String username) {
        return userRepo.findByUsername(username)
                .map(postRepo::findAllByAuthor)
                .orElseThrow(() -> ClientErrors.userNotFound(username))
                .stream()
                .map(this::toDto)
                .toList();
    }

    public PostDto get(UUID postId) {
        return postRepo.findById(postId)
                .map(this::toDto)
                .orElseThrow(() -> ClientErrors.postNotFound(postId));
    }

    public void delete(UUID postId, String username) {
        User user = userRepo.findByUsername(username).orElseThrow(() -> ClientErrors.userNotFound(username));
        Post post = postRepo.findById(postId)
                .orElseThrow(() -> ClientErrors.postNotFound(postId));
        if (post.getAuthor().equals(user) || user.getRoles().contains(Roles.ADMIN)) {
            postRepo.delete(post);
        } else {
            throw ClientErrors.forbidden("ADMIN");
        }
    }

    private PostDto toDto(Post post) {
        return new PostDto(post.getId(), post.getContent(), post.getAuthor().getUsername());
    }
}
