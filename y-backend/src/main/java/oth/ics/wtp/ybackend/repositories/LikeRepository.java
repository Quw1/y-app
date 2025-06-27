package oth.ics.wtp.ybackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import oth.ics.wtp.ybackend.entities.Like;
import oth.ics.wtp.ybackend.entities.Post;
import oth.ics.wtp.ybackend.entities.User;

import java.util.Optional;
import java.util.UUID;

public interface LikeRepository extends JpaRepository<Like, UUID> {

    Optional<Like> findByUserAndPost(User user, Post post);

    boolean existsByUser_UsernameAndPost_Id(String userUsername, UUID postId);

    boolean existsByUserAndPost(User user, Post post);

    int countByPost(Post post);
}

