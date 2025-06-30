package oth.ics.wtp.ybackend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import oth.ics.wtp.ybackend.entities.Post;
import oth.ics.wtp.ybackend.entities.User;

import java.util.List;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {

    List<Post> findAllByAuthor(User author);

    List<Post> findAllByAuthor_Username(String authorUsername);

    List<Post> findByContentContainingIgnoreCase(String keyword);

    List<Post> findTop20ByOrderByCreatedAtDesc();

}
