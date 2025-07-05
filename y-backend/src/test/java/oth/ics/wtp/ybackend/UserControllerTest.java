package oth.ics.wtp.ybackend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ResponseStatusException;
import oth.ics.wtp.ybackend.Roles;
import oth.ics.wtp.ybackend.YControllerTestBase;
import oth.ics.wtp.ybackend.controllers.LikeController;
import oth.ics.wtp.ybackend.controllers.PostController;
import oth.ics.wtp.ybackend.controllers.UserController;
import oth.ics.wtp.ybackend.dtos.CreatePostDto;
import oth.ics.wtp.ybackend.dtos.CreateUserDto;
import oth.ics.wtp.ybackend.dtos.TrendingUserDto;
import oth.ics.wtp.ybackend.dtos.UserDto;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class UserControllerTest extends YControllerTestBase {
    @Autowired private UserController controller;
    @Autowired private PostController postController;
    @Autowired private LikeController likeController;

    @Test public void testCreateList() {
        controller.createUser(new CreateUserDto("anotheruser", "Another User", "9876"));
        controller.createUser(new CreateUserDto("yetanotheruser", "Yet Another User", "yet9876"));
        List<UserDto> users = controller.listUsers(admin0());
        assertTrue(users.stream().anyMatch(u -> u.username().equals("anotheruser")
                && u.roles().contains(Roles.USER)));
        assertTrue(users.stream().anyMatch(u -> u.username().equals("yetanotheruser")
                && u.roles().contains(Roles.USER)));
    }

    @Test public void testCreateGetDelete() {
        controller.createUser(new CreateUserDto("anotheruser", "Another User", "9876"));
        UserDto user = controller.getUser(admin0(), "anotheruser");
        assertEquals("anotheruser", user.username());
        assertEquals("Another User", user.displayName());
        controller.deleteUser(admin0(), "anotheruser");
        assertThrows(ResponseStatusException.class, () -> controller.getUser(admin0(), "anotheruser"));
    }

    @Test public void testCreateWithExistingUsername() {
        assertThrows(ResponseStatusException.class, () -> controller.createUser(new CreateUserDto(USER1_USERNAME, "Another User", "9876")));
    }

    @Test public void testCreateWithInvalidCredentials() {
        assertThrows(ResponseStatusException.class, () -> controller.createUser(new CreateUserDto("", "Another User", "9876")));
        assertThrows(ResponseStatusException.class, () -> controller.createUser(new CreateUserDto("anotheruser", "Another User", "")));
        assertThrows(ResponseStatusException.class, () -> controller.createUser(new CreateUserDto("", "Another User", "")));
    }

    @Test public void testDeleteUserWithLikes() {
        UUID postId = postController.createPost(user1(), new CreatePostDto("test post")).id();
        controller.createUser(new CreateUserDto("anotheruser", "Another User", "9876"));
        likeController.likePost(mockRequest("anotheruser", "9876"), postId.toString());
        int likeCount = postController.getPost(user1(), postId.toString()).likeCount();
        assertEquals(1, likeCount);
        assertDoesNotThrow(() -> controller.deleteUser(admin0(), "anotheruser"));
        likeCount = postController.getPost(user1(), postId.toString()).likeCount();
        assertEquals(0, likeCount);
    }

    @Test public void testDeleteUserWithPosts() {
        controller.createUser(new CreateUserDto("anotheruser", "Another User", "9876"));
        UUID postId = postController.createPost(mockRequest("anotheruser", "9876"), new CreatePostDto("test post")).id();
        assertDoesNotThrow(() -> controller.deleteUser(admin0(), "anotheruser"));
        assertThrows(ResponseStatusException.class, () -> postController.getPost(user1(), postId.toString()));
    }

    @Test public void testDeleteUserNonadmin() {
        controller.createUser(new CreateUserDto("anotheruser", "Another User", "9876"));
        assertThrows(ResponseStatusException.class, () -> controller.deleteUser(user1(), "anotheruser"));
    }

    @Test public void testSearchUsers() {
        List<UserDto> users = controller.searchUsers(user1(), "b");
        assertEquals(1, users.size());
        assertEquals(USER1_USERNAME, users.getFirst().username());

        controller.createUser(new CreateUserDto("ben_smith", "Benny", "9876"));
        users = controller.searchUsers(user1(), "b");
        assertEquals(2, users.size());
        assertTrue(users.stream().anyMatch(u -> u.username().equals("ben_smith")));
        assertTrue(users.stream().anyMatch(u -> u.username().equals(USER1_USERNAME)));
    }

    @Test public void testSearchUsersThatReturnsEmptyList() {
        List<UserDto> users = controller.searchUsers(user1(), "z");
        assertEquals(0, users.size());
    }

    @Test public void testTrendingUsers() {
        UUID postId1 = postController.createPost(user1(), new CreatePostDto("test post")).id();
        UUID postId2 = postController.createPost(user2(), new CreatePostDto("test post 2")).id();
        likeController.likePost(admin0(), postId1.toString());
        likeController.likePost(user1(), postId2.toString());
        likeController.likePost(admin0(), postId2.toString());

        List<TrendingUserDto> users = controller.getTrendingAuthors(user1());
        assertEquals(2, users.size());
        assertEquals(USER2_USERNAME, users.get(0).username());
        assertEquals(USER1_USERNAME, users.get(1).username());
    }

    @Test public void testTrendingUsersEmpty() {
        List<TrendingUserDto> users = controller.getTrendingAuthors(user1());
        assertEquals(0, users.size());
    }
}
