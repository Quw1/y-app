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
import oth.ics.wtp.ybackend.entities.User;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class FollowControllerTest extends YControllerTestBase {
    @Autowired private UserController controller;
    @Autowired private PostController postController;
    @Autowired private LikeController likeController;
    @Autowired private FollowController followController;


    @Test public void testFollowUser() {
        assertDoesNotThrow(() -> followController.follow(user1(), USER2_USERNAME));
    }

    @Test public void testUnfollowUser() {
        followController.follow(user1(), USER2_USERNAME);
        assertDoesNotThrow(() -> followController.unfollow(user1(), USER2_USERNAME));
    }

    @Test public void testUnfollowNonfollowedUser() {
        assertThrows(ResponseStatusException.class, () -> followController.unfollow(user1(), USER2_USERNAME));
    }

    @Test public void testDoubleFollowUser() {
        assertDoesNotThrow(() -> followController.follow(user1(), USER2_USERNAME));
        assertThrows(ResponseStatusException.class,() -> followController.follow(user1(), USER2_USERNAME));
    }

    @Test public void testDoubleUnfollowUser() {
        followController.follow(user1(), USER2_USERNAME);
        assertDoesNotThrow(() -> followController.unfollow(user1(), USER2_USERNAME));
        assertThrows(ResponseStatusException.class, () -> followController.unfollow(user1(), USER2_USERNAME));
    }

    @Test public void tessFollowUnfollowUserAgain() {
        followController.follow(user1(), USER2_USERNAME);
        followController.unfollow(user1(), USER2_USERNAME);
        assertDoesNotThrow(() -> followController.follow(user1(), USER2_USERNAME));
        assertDoesNotThrow(() -> followController.unfollow(user1(), USER2_USERNAME));
    }

    @Test public void testFollowUnfollowNonexistentUser() {
        assertThrows(ResponseStatusException.class,() -> followController.follow(user1(), "anotheruser"));
        assertThrows(ResponseStatusException.class,() -> followController.unfollow(user1(), "anotheruser"));
    }

    @Test public void testFollowUnfollowYourself() {
        assertThrows(ResponseStatusException.class,() -> followController.follow(user1(), USER1_USERNAME));
        assertThrows(ResponseStatusException.class,() -> followController.unfollow(user1(), USER1_USERNAME));
    }

    @Test public void testGetUserFollowersEmpty() {
        assertDoesNotThrow(() -> followController.listFollowers(user1(), USER1_USERNAME));
        List<UserDto> followers = followController.listFollowers(user1(), USER1_USERNAME);
        assertEquals(0, followers.size());
    }

    @Test public void testGetUserFollowers() {
        followController.follow(user1(), USER2_USERNAME);
        followController.follow(admin0(), USER2_USERNAME);
        List<UserDto> followers = followController.listFollowers(user1(), USER2_USERNAME);
        assertEquals(2, followers.size());
        assertTrue(followers.stream().anyMatch(u -> u.username().equals(USER1_USERNAME)));
        assertTrue(followers.stream().anyMatch(u -> u.username().equals(ADMIN0_USERNAME)));
    }

    @Test public void testGetUserFollowingEmpty() {
        assertDoesNotThrow(() -> followController.listFollowing(user1(), USER1_USERNAME));
        List<UserDto> following = followController.listFollowing(user1(), USER1_USERNAME);
        assertEquals(0, following.size());
    }

    @Test public void testGetUserFollowing() {
        followController.follow(user1(), USER2_USERNAME);
        followController.follow(user1(), ADMIN0_USERNAME);
        List<UserDto> following = followController.listFollowing(user1(), USER1_USERNAME);
        assertEquals(2, following.size());
        assertTrue(following.stream().anyMatch(u -> u.username().equals(USER2_USERNAME)));
        assertTrue(following.stream().anyMatch(u -> u.username().equals(ADMIN0_USERNAME)));
    }

}
