package oth.ics.wtp.ybackend.controllers;


import jakarta.servlet.http.HttpServletRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import oth.ics.wtp.ybackend.dtos.CreateUserDto;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.services.AuthService;
import oth.ics.wtp.ybackend.services.FollowService;
import oth.ics.wtp.ybackend.services.UserService;

import java.util.List;

import static oth.ics.wtp.ybackend.Roles.ADMIN;


@RestController
public class UserController {

    private final AuthService authService;
    private final UserService userService;

    public UserController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "users", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserDto> listUsers(HttpServletRequest request) {
        authService.requireRole(request, ADMIN);
        User user = authService.logIn(request);
        return userService.list(user);
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "search", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<UserDto> searchUsers(HttpServletRequest request, @RequestParam("q") String q) {
        User user = authService.logIn(request);
        return userService.search(user, q);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping(value = "users", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto createUser(@RequestBody CreateUserDto createUser) {
        return userService.create(createUser);
    }

    @SecurityRequirement(name = "basicAuth")
    @GetMapping(value = "users/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto getUser(HttpServletRequest request, @PathVariable String username) {
        //authService.requireRole(request, ADMIN);
        User user = authService.logIn(request);
        return userService.get(user, username);
    }

    @SecurityRequirement(name = "basicAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping(value = "users/{username}")
    public void deleteUser(HttpServletRequest request, @PathVariable String username) {
        authService.requireRole(request, ADMIN);
        userService.delete(username);
    }

    @SecurityRequirement(name = "basicAuth")
    @PostMapping(value = "users/login", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserDto logIn(HttpServletRequest request) {
        User user = authService.logIn(request);
        return userService.get(user, user.getUsername());
    }

    @SecurityRequirement(name = "basicAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping(value = "users/logout")
    public void logOut(HttpServletRequest request) {
        authService.logOut(request);
    }

//    @SecurityRequirement(name = "basicAuth")
//    @PostMapping("users/{username}/follow")
//    public void follow(HttpServletRequest request, @PathVariable String username) {
//        User follower = authService.logIn(request);
//        followService.follow(follower.getUsername(), username);
//    }
//
//    @SecurityRequirement(name = "basicAuth")
//    @DeleteMapping("users/{username}/follow")
//    public void unfollow(HttpServletRequest request, @PathVariable String username) {
//        User follower = authService.logIn(request);
//        followService.unfollow(follower.getUsername(), username);
//    }
}
