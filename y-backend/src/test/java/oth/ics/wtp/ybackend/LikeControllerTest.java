package oth.ics.wtp.ybackend;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;
import oth.ics.wtp.ybackend.Roles;
import oth.ics.wtp.ybackend.YControllerTestBase;
import oth.ics.wtp.ybackend.controllers.FollowController;
import oth.ics.wtp.ybackend.controllers.LikeController;
import oth.ics.wtp.ybackend.controllers.PostController;
import oth.ics.wtp.ybackend.controllers.UserController;
import oth.ics.wtp.ybackend.dtos.CreatePostDto;
import oth.ics.wtp.ybackend.dtos.CreateUserDto;
import oth.ics.wtp.ybackend.dtos.PostDto;
import oth.ics.wtp.ybackend.dtos.UserDto;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class LikeControllerTest extends YControllerTestBase {
    @Autowired private UserController controller;
    @Autowired private PostController postController;
    @Autowired private LikeController likeController;
    @Autowired private FollowController followController;

    private UUID postId1;
    private UUID postId2;


    @BeforeEach
    @Override public void beforeEach() {
        super.beforeEach();
        postId1 = postController.createPost(user2(), new CreatePostDto("test post")).id();
        postId2 = postController.createPost(user1(), new CreatePostDto("test post 2")).id();
    }

    @Test public void testLikePost() {
        assertDoesNotThrow(() -> likeController.likePost(user1(), postId1.toString()));
    }

    @Test public void testUnlikePost() {
        likeController.likePost(user1(), postId1.toString());
        assertDoesNotThrow(() -> likeController.unlikePost(user1(), postId1.toString()));
    }

    @Test public void testUnlikeNonlikedPost() {
        assertThrows(ResponseStatusException.class, () -> likeController.unlikePost(user1(), postId1.toString()));
    }

    @Test public void testDoubleLikePost() {
        assertDoesNotThrow(() -> likeController.likePost(user1(), postId1.toString()));
        assertThrows(ResponseStatusException.class,() -> likeController.likePost(user1(), postId1.toString()));
    }

    @Test public void testDoubleUnlikePost() {
        likeController.likePost(user1(), postId1.toString());
        assertDoesNotThrow(() -> likeController.unlikePost(user1(), postId1.toString()));
        assertThrows(ResponseStatusException.class, () -> likeController.unlikePost(user1(), postId1.toString()));
    }

    @Test public void testLikeUnlikePostAgain() {
        likeController.likePost(user1(), postId1.toString());
        likeController.unlikePost(user1(), postId1.toString());
        assertDoesNotThrow(() -> likeController.likePost(user1(), postId1.toString()));
        assertDoesNotThrow(() -> likeController.unlikePost(user1(), postId1.toString()));
    }

    @Test public void testLikeUnlikeNonexistentPost() {
        assertThrows(ResponseStatusException.class,() -> likeController.likePost(user1(), UUID.randomUUID().toString()));
        assertThrows(ResponseStatusException.class,() -> likeController.unlikePost(user1(), UUID.randomUUID().toString()));
    }

    @Test public void testLikeUnlikeOwnPost() {
        assertThrows(ResponseStatusException.class,() -> likeController.likePost(user2(), postId1.toString()));
        assertThrows(ResponseStatusException.class,() -> likeController.unlikePost(user2(), postId1.toString()));
    }

}
