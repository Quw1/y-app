package oth.ics.wtp.ybackend.controllers;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.services.AuthService;
import oth.ics.wtp.ybackend.services.FollowService;
import oth.ics.wtp.ybackend.services.UserService;

import java.util.List;

@RestController
@RequestMapping("users")
public class FollowController {

    private final FollowService followService;
    private final AuthService authService;

    public FollowController(FollowService followService, AuthService authService) {
        this.followService = followService;
        this.authService = authService;
    }

    // Follow the user
    @SecurityRequirement(name = "basicAuth")
    @PostMapping("{userId}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void follow(HttpServletRequest request, @PathVariable String userId) {
        User follower = authService.getAuthenticatedUser(request);
        followService.follow(follower.getUsername(), userId);
    }

    // Unfollow the user
    @SecurityRequirement(name = "basicAuth")
    @PostMapping("{userId}/unfollow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow(HttpServletRequest request, @PathVariable String userId) {
        User follower = authService.getAuthenticatedUser(request);
        followService.unfollow(follower.getUsername(), userId);
    }

    // Get followers of the user
    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "{username}/followers", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserDto> listFollowers(HttpServletRequest request, @PathVariable String username) {
        User user = authService.getAuthenticatedUser(request);
        return followService.listFollowers(user, username);
    }

    // Get following of the user
    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "{username}/following", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserDto> listFollowing(HttpServletRequest request, @PathVariable String username) {
        User user = authService.getAuthenticatedUser(request);
        return followService.listFollowing(user, username);
    }
}

