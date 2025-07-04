package oth.ics.wtp.ybackend;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

public class ClientErrors {
    private static final Logger logger = LoggerFactory.getLogger(ClientErrors.class);

    public static ResponseStatusException authorCantLikePost(String username) {
        return log(new ResponseStatusException(HttpStatus.FORBIDDEN, "Post can't be liked by author " + username));
    }

    public static ResponseStatusException unauthorized(String e) {
        return log(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Valid credentials required" + e));
    }

    public static ResponseStatusException forbidden(String role) {
        return log(new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing role: " + role));
    }

    public static ResponseStatusException postNotFound(UUID id) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "Post with id " + id + " not found"));
    }

    public static ResponseStatusException invalid(String reason) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, reason));
    }

    public static ResponseStatusException postAlreadyLiked(String username, UUID postId) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Post already liked by user " + username + "for post " + postId));
    }

    public static ResponseStatusException likeNotFound(String username, UUID postId) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "Like from user" + username + "for post " + postId + " not found"));
    }

//    public static ResponseStatusException commentNotFound(UUID id) {
//        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment with id " + id + " not found"));
//    }
//
//    public static ResponseStatusException commentDeleteForbidden(UUID commentId) {
//        return log(new ResponseStatusException(HttpStatus.FORBIDDEN, "You can't delete this comment " + commentId));
//    }

    public static ResponseStatusException userNotFound(String name) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "User with name " + name + " not found"));
    }

    public static ResponseStatusException userNameTaken(String name) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already taken: " + name));
    }

    public static ResponseStatusException invalidCredentials() {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid credentials"));
    }

    public static ResponseStatusException alreadyFollowing(String followerUsername, String followingUsername) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "User " + followerUsername + " already following " + followingUsername));
    }

    public static ResponseStatusException cantSelfFollow(String followerUsernamee) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Can't self follow " + followerUsernamee));
    }

    public static ResponseStatusException followNotFound(String followerUsername, String followingUsername) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "No follow found for " + followerUsername + " following " + followingUsername));
    }


    private static ResponseStatusException log(ResponseStatusException e) {
        logger.error(ExceptionUtils.getMessage(e) + "\n" + ExceptionUtils.getStackTrace(e));
        return e;
    }

    public static void logToConsole (String info) {
        logger.info(info);
    }
}
