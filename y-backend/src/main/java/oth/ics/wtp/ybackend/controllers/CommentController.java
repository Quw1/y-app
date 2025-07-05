//package oth.ics.wtp.ybackend.controllers;
//
//import io.swagger.v3.oas.annotations.security.SecurityRequirement;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.web.bind.annotation.*;
//import oth.ics.wtp.ybackend.dtos.CommentDto;
//import oth.ics.wtp.ybackend.dtos.CreateCommentDto;
//import oth.ics.wtp.ybackend.entities.User;
//import oth.ics.wtp.ybackend.services.AuthService;
//import oth.ics.wtp.ybackend.services.CommentService;
//
//import java.util.List;
//import java.util.UUID;
//
//@RestController
//public class CommentController {
//
//    private final CommentService commentService;
//    private final AuthService authService;
//
//    public CommentController(CommentService commentService, AuthService authService) {
//        this.commentService = commentService;
//        this.authService = authService;
//    }
//
//    @GetMapping(value = "posts/{postId}/comments", produces = MediaType.APPLICATION_JSON_VALUE)
//    public List<CommentDto> listComments(@PathVariable String postId) {
//        return commentService.listForPost(UUID.fromString(postId));
//    }
//
//    @SecurityRequirement(name = "basicAuth")
//    @PostMapping(value = "posts/{postId}/comments", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    @ResponseStatus(HttpStatus.CREATED)
//    public CommentDto createComment(HttpServletRequest request, @PathVariable String postId, @RequestBody CreateCommentDto createDto) {
//        User user = authService.logIn(request);
//        return commentService.create(createDto,  user.getUsername(), UUID.fromString(postId));
//    }
//
//    @SecurityRequirement(name = "basicAuth")
//    @DeleteMapping("comments/{commentId}")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void deleteComment(HttpServletRequest request, @PathVariable String commentId) {
//        User user = authService.logIn(request);
//        commentService.delete(commentId, user.getUsername());
//    }
//}