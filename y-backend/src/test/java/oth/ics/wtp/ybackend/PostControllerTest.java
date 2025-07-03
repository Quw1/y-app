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

public class PostControllerTest extends YControllerTestBase {
    @Autowired private UserController controller;
    @Autowired private PostController postController;
    @Autowired private LikeController likeController;
    @Autowired private FollowController followController;

    private UUID postId1;
    private UUID postId2;


    @BeforeEach
    @Override public void beforeEach() {
        super.beforeEach();
        postId1 = postController.createPost(user1(), new CreatePostDto("test post")).id();
        postId2 = postController.createPost(user2(), new CreatePostDto("test post 2")).id();
    }

    @Test public void testDiscoverPosts() {
        controller.createUser(new CreateUserDto("anotheruser", "Another User", "9876"));

        UUID postId1_1 = postController.createPost(user1(), new CreatePostDto("test post")).id();
        UUID postId3 = postController.createPost(admin0(), new CreatePostDto("test post")).id();

        List<PostDto> posts = postController.getDiscover(user1());
        assertEquals(4, posts.size());

        assertEquals(postId3, posts.get(0).id());
        assertEquals(postId1_1, posts.get(1).id());
        assertEquals(postId2, posts.get(2).id());
        assertEquals(postId1, posts.get(3).id());

        likeController.likePost(user2(), postId1.toString());
        likeController.likePost(admin0(), postId1.toString());
        likeController.likePost(mockRequest("anotheruser", "9876"), postId1.toString());

        likeController.likePost(user1(), postId3.toString());
        likeController.likePost(user2(), postId3.toString());

        likeController.likePost(admin0(), postId2.toString());

        posts = postController.getDiscover(user1());
        assertEquals(4, posts.size());

        assertEquals(postId1, posts.get(0).id());
        assertEquals(postId3, posts.get(1).id());
        assertEquals(postId2, posts.get(2).id());
        assertEquals(postId1_1, posts.get(3).id());
    }

    @Test public void testFeedEmpty() {
        List<PostDto> posts = postController.getFeed(admin0());
        assertEquals(0, posts.size());
    }

    @Test public void testFeed() {
        UUID postId1_1 = postController.createPost(user1(), new CreatePostDto("test post")).id();
        UUID postId3 = postController.createPost(admin0(), new CreatePostDto("test post")).id();

        List<PostDto> posts = postController.getFeed(user1());
        assertEquals(2, posts.size());

        assertEquals(postId1_1, posts.get(0).id());
        assertEquals(postId1, posts.get(1).id());

        followController.follow(user1(), USER2_USERNAME);

        posts = postController.getFeed(user1());
        assertEquals(3, posts.size());

        assertEquals(postId1_1, posts.get(0).id());
        assertEquals(postId2, posts.get(1).id());
        assertEquals(postId1, posts.get(2).id());

        followController.unfollow(user1(), USER2_USERNAME);
        followController.follow(user1(), ADMIN0_USERNAME);

        posts = postController.getFeed(user1());
        assertEquals(3, posts.size());

        assertEquals(postId3, posts.get(0).id());
        assertEquals(postId1_1, posts.get(1).id());
        assertEquals(postId1, posts.get(2).id());
    }

    @Test public void testCreatePost() {
        assertDoesNotThrow(() -> postController.createPost(user1(), new CreatePostDto("test post")).id());
    }

    @Test public void testGetPost() {
        assertDoesNotThrow(() -> postController.getPost(user1(), postId1.toString()).id());
        assertEquals(postId1, postController.getPost(user1(), postId1.toString()).id());
        assertEquals(USER1_USERNAME, postController.getPost(user1(), postId1.toString()).authorUsername());

        assertEquals(postId1, postController.getPost(user2(), postId1.toString()).id());
        assertEquals(USER1_USERNAME, postController.getPost(user1(), postId1.toString()).authorUsername());
    }

    @Test public void testGetNonexistentPost() {
        assertThrows(ResponseStatusException.class, () -> postController.deletePost(user1(), UUID.randomUUID().toString()));
    }

    @Test public void testDeletePost() {
        assertDoesNotThrow(() -> postController.deletePost(user1(), postId1.toString()));
        assertThrows(ResponseStatusException.class, () -> postController.getPost(user1(), postId1.toString()));

        assertThrows(ResponseStatusException.class, () -> postController.deletePost(user1(), postId2.toString()));
    }

    @Test public void testGetUserPostsTrivial() {
        assertDoesNotThrow(() -> postController.getUserPosts(user1(), USER1_USERNAME));
    }

    @Test public void testGetPostsOfNonexistentUser() {
        assertThrows(ResponseStatusException.class, () -> postController.getUserPosts(user1(), UUID.randomUUID().toString()));
    }

    @Test public void testGetUserPostsEmpty() {
        List<PostDto> posts = postController.getUserPosts(user1(), ADMIN0_USERNAME);
        assertEquals(0, posts.size());
    }

    @Test public void testGetUserPostsComplex() {
        UUID postId1_1 = postController.createPost(user1(), new CreatePostDto("test post 2")).id();
        List<PostDto> posts = postController.getUserPosts(user2(), USER1_USERNAME);
        assertEquals(2, posts.size());
        assertEquals(postId1_1, posts.get(0).id());
        assertEquals(postId1, posts.get(1).id());

        UUID postId1_2 = postController.createPost(user1(), new CreatePostDto("test post 3")).id();
        posts = postController.getUserPosts(user2(), USER1_USERNAME);
        assertEquals(3, posts.size());
        assertEquals(postId1_2, posts.get(0).id());
        assertEquals(postId1_1, posts.get(1).id());
        assertEquals(postId1, posts.get(2).id());

        postController.deletePost(user1(), postId1_1.toString());
        posts = postController.getUserPosts(user2(), USER1_USERNAME);
        assertEquals(2, posts.size());
        assertEquals(postId1_2, posts.get(0).id());
        assertEquals(postId1, posts.get(1).id());
    }

    @Test public void testPostEmptyContent() {
        assertThrows(ResponseStatusException.class, () -> postController.createPost(user1(), new CreatePostDto("")));
    }


}
