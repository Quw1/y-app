package oth.ics.wtp.ybackend.controllers;


import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.services.AuthService;
import oth.ics.wtp.ybackend.services.LikeService;

import java.util.UUID;

@RestController
public class LikeController {

    private final LikeService likeService;
    private final AuthService authService;

    public LikeController(LikeService likeService, AuthService authService) {
        this.likeService = likeService;
        this.authService = authService;
    }

    @SecurityRequirement(name = "basicAuth")
    @PostMapping("posts/{postId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void likePost(HttpServletRequest request, @PathVariable String postId) {
        User user = authService.getAuthenticatedUser(request);
        likeService.likePost(UUID.fromString(postId), user.getUsername());
    }

    @SecurityRequirement(name = "basicAuth")
    @PostMapping("posts/{postId}/unlike")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlikePost(HttpServletRequest request, @PathVariable String postId) {
        User user = authService.getAuthenticatedUser(request);
        likeService.unlikePost(UUID.fromString(postId), user.getUsername());
    }
}

