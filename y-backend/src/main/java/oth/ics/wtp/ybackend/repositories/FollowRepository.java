package oth.ics.wtp.ybackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import oth.ics.wtp.ybackend.entities.Follow;
import oth.ics.wtp.ybackend.entities.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FollowRepository extends JpaRepository<Follow, UUID> {

    boolean existsByFollowerAndFollowing(User follower, User following);

    boolean existsByFollower_UsernameAndFollowing_Username(String followerUsername, String followingUsername);

    Optional<Follow> findByFollowerAndFollowing(User follower, User following);

    List<Follow> findAllByFollower(User follower);  // who i follow

    List<Follow> findAllByFollowing(User following); // who follows me
}
