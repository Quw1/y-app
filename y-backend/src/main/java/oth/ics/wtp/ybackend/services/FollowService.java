package oth.ics.wtp.ybackend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import oth.ics.wtp.ybackend.ClientErrors;
import oth.ics.wtp.ybackend.dtos.UserDto;
import oth.ics.wtp.ybackend.entities.Follow;
import oth.ics.wtp.ybackend.entities.User;
import oth.ics.wtp.ybackend.repositories.FollowRepository;
import oth.ics.wtp.ybackend.repositories.UserRepository;

import java.util.List;
import java.util.UUID;

@Service
public class FollowService {

    private final FollowRepository followRepo;
    private final UserRepository userRepo;

    @Autowired
    public FollowService(FollowRepository followRepo, UserRepository userRepo) {
        this.followRepo = followRepo;
        this.userRepo = userRepo;
    }

    public void follow(String followerUsername, String followingUsername) {
        if (followerUsername.equals(followingUsername)) {
            throw ClientErrors.cantSelfFollow(followerUsername);
        }

        User follower = userRepo.findByUsername(followerUsername)
                .orElseThrow(() -> ClientErrors.userNotFound(followerUsername));
        User following = userRepo.findByUsername(followingUsername)
                .orElseThrow(() -> ClientErrors.userNotFound(followingUsername));

        if (followRepo.existsByFollowerAndFollowing(follower, following)) {
            throw ClientErrors.alreadyFollowing(followerUsername, followingUsername);
        }

        Follow follow = Follow.builder()
                .follower(follower)
                .following(following)
                .build();

        followRepo.save(follow);
    }

    public void unfollow(String followerUsername, String followingUsername) {
        User follower = userRepo.findByUsername(followerUsername)
                .orElseThrow(() -> ClientErrors.userNotFound(followerUsername));
        User following = userRepo.findByUsername(followingUsername)
                .orElseThrow(() -> ClientErrors.userNotFound(followingUsername));

        Follow follow = followRepo.findByFollowerAndFollowing(follower, following)
                .orElseThrow(() -> ClientErrors.followNotFound(followerUsername, followingUsername));

        followRepo.delete(follow);
    }

    public List<UserDto> listFollowers(User currentUser, String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));

        return followRepo.findAllByFollowing(user).stream()
                .map(Follow::getFollower)
                .map(userr -> UserService.toDto(userr, currentUser, followRepo))
                .toList();
    }

    public List<UserDto> listFollowing(User currentUser, String username) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> ClientErrors.userNotFound(username));

        return followRepo.findAllByFollower(user).stream()
                .map(Follow::getFollowing)
                .map(userr -> UserService.toDto(userr, currentUser, followRepo))
                .toList();
    }

}
