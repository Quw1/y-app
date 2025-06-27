package oth.ics.wtp.ybackend;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

public class ClientErrors {
    private static final Logger logger = LoggerFactory.getLogger(ClientErrors.class);

    public static ResponseStatusException unauthorized() {
        return log(new ResponseStatusException(HttpStatus.UNAUTHORIZED, "valid Basic credentials required"));
    }

    public static ResponseStatusException forbidden(String role) {
        return log(new ResponseStatusException(HttpStatus.FORBIDDEN, "missing role: " + role));
    }

    public static ResponseStatusException postNotFound(UUID id) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "post with id " + id));
    }

    public static ResponseStatusException invalid(String reason) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, reason));
    }

    public static ResponseStatusException postAlreadyLiked(String username, UUID postId) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "post already liked by user " + username + "for post " + postId));
    }

    public static ResponseStatusException likeNotFound(String username, UUID postId) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "like from user" + username + "for post " + postId));
    }

    public static ResponseStatusException commentNotFound(UUID id) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "comment with id " + id));
    }

    public static ResponseStatusException commentDeleteForbidden(UUID commentId) {
        return log(new ResponseStatusException(HttpStatus.FORBIDDEN, "You can't delete this comment " + commentId));
    }

    public static ResponseStatusException userNotFound(String name) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "user with name " + name));
    }

    public static ResponseStatusException userNameTaken(String name) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "user name already taken: " + name));
    }

    public static ResponseStatusException invalidCredentials() {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid credentials"));
    }

    public static ResponseStatusException alreadyFollowing(String followerUsername, String followingUsername) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "user " + followerUsername + " already following " + followingUsername));
    }

    public static ResponseStatusException cantSelfFollow(String followerUsernamee) {
        return log(new ResponseStatusException(HttpStatus.BAD_REQUEST, "cant self follow " + followerUsernamee));
    }

    public static ResponseStatusException followNotFound(String followerUsername, String followingUsername) {
        return log(new ResponseStatusException(HttpStatus.NOT_FOUND, "no follow found for " + followerUsername + " following " + followingUsername));
    }


    private static ResponseStatusException log(ResponseStatusException e) {
        logger.error(ExceptionUtils.getMessage(e) + "\n" + ExceptionUtils.getStackTrace(e));
        return e;
    }

    public static void logToConsole (String info) {
        logger.info(info);
    }
}
