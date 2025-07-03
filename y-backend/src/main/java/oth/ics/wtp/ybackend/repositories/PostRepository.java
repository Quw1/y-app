package oth.ics.wtp.ybackend.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import oth.ics.wtp.ybackend.entities.Post;
import oth.ics.wtp.ybackend.entities.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {

    List<Post> findAllByAuthorOrderByCreatedAtDesc(User author);

    List<Post> findAllByAuthor_UsernameOrderByCreatedAtDesc(String authorUsername);

    List<Post> findByContentContainingIgnoreCase(String keyword);

    List<Post> findTop20ByOrderByCreatedAtDesc();

    List<Post> findAllByAuthorInOrderByCreatedAtDesc(List<User> authors);

    @Query("""
    SELECT p FROM Post p
    WHERE p.createdAt >= :since
    ORDER BY SIZE(p.likes) DESC, p.createdAt DESC
    """)
    List<Post> findTopPostsSince(@Param("since") LocalDateTime since, Pageable pageable);

    @Query("""
    SELECT p.author AS author, COUNT(l.id) AS likes
    FROM Post p
    JOIN Like l ON l.post = p
    WHERE p.createdAt >= :since
    GROUP BY p.author
    ORDER BY likes DESC
""")
    List<Object[]> findTrendingAuthors(@Param("since") LocalDateTime since, Pageable pageable);

}
