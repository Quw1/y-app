package oth.ics.wtp.ybackend.controllers;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.ybackend.dtos.CreatePostDto;
import oth.ics.wtp.ybackend.dtos.PostDto;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.services.AuthService;
import oth.ics.wtp.ybackend.services.PostService;
import oth.ics.wtp.ybackend.entities.User;

import java.util.List;
import java.util.UUID;

@RestController
public class PostController {

    private final PostService postService;
    private final AuthService authService;

    public PostController(PostService postService, AuthService authService) {
        this.postService = postService;
        this.authService = authService;
    }

    @GetMapping(value = "posts", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PostDto> getAllPosts(HttpServletRequest request) {
        User user = authService.logIn(request);
        return postService.listRecent(user.getUsername());
    }

    @GetMapping(value = "posts/{postId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public PostDto getPost(HttpServletRequest request, @PathVariable String postId) {
        User user = authService.logIn(request);
        return postService.get(UUID.fromString(postId), user.getUsername());
    }

    @SecurityRequirement(name = "basicAuth")
    @PostMapping(value = "posts", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PostDto createPost(HttpServletRequest request, @RequestBody CreatePostDto createPostDto) {
        User author = authService.logIn(request);
        return postService.create(createPostDto, author.getUsername());
    }

    @SecurityRequirement(name = "basicAuth")
    @DeleteMapping("posts/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(HttpServletRequest request, @PathVariable String postId) {
        User user = authService.logIn(request);
        postService.delete(UUID.fromString(postId), user.getUsername());
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "users/{username}/posts", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<PostDto> getUserPosts(HttpServletRequest request, @PathVariable String username) {
        User user = authService.logIn(request);
        return postService.getByUser(username, user.getUsername());
    }
}
