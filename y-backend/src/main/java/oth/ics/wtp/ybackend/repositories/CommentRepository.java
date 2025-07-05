//package oth.ics.wtp.ybackend.repositories;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import oth.ics.wtp.ybackend.entities.Comment;
//import oth.ics.wtp.ybackend.entities.Post;
//
//import java.util.List;
//import java.util.UUID;
//
//public interface CommentRepository extends JpaRepository<Comment, UUID> {
//
//    List<Comment> findAllByPost(Post post);
//
//    List<Comment> findByPost_Id(UUID postId);
//}
//
