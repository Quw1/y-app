//package oth.ics.wtp.ybackend.services;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import oth.ics.wtp.ybackend.ClientErrors;
//import oth.ics.wtp.ybackend.dtos.CommentDto;
//import oth.ics.wtp.ybackend.dtos.CreateCommentDto;
//import oth.ics.wtp.ybackend.entities.Comment;
//import oth.ics.wtp.ybackend.entities.Post;
//import oth.ics.wtp.ybackend.entities.User;
//import oth.ics.wtp.ybackend.repositories.CommentRepository;
//import oth.ics.wtp.ybackend.repositories.PostRepository;
//import oth.ics.wtp.ybackend.repositories.UserRepository;
//
//import java.util.List;
//import java.util.UUID;
//
//@Service
//public class CommentService {
//
//    private final CommentRepository commentRepo;
//    private final PostRepository postRepo;
//    private final UserRepository userRepo;
//
//    @Autowired
//    public CommentService(CommentRepository commentRepo, PostRepository postRepo, UserRepository userRepo) {
//        this.commentRepo = commentRepo;
//        this.postRepo = postRepo;
//        this.userRepo = userRepo;
//    }
//
//    public CommentDto create(CreateCommentDto dto, String authorUsername, UUID postId) {
//        if (dto.content() == null || dto.content().isBlank()) {
//            throw ClientErrors.invalid("Comment content cannot be empty.");
//        }
//
//        User author = userRepo.findByUsername(authorUsername)
//                .orElseThrow(() -> ClientErrors.userNotFound(authorUsername));
//
//        Post post = postRepo.findById(postId)
//                .orElseThrow(() -> ClientErrors.postNotFound(postId));
//
//        Comment comment = Comment.builder()
//                .content(dto.content())
//                .author(author)
//                .post(post)
//                .build();
//
//        commentRepo.save(comment);
//        return toDto(comment);
//    }
//
//    public List<CommentDto> listForPost(UUID postId) {
//        return postRepo.findById(postId)
//                .map(commentRepo::findAllByPost)
//                .orElseThrow(() -> ClientErrors.postNotFound(postId))
//                .stream()
//                .map(this::toDto)
//                .toList();
//    }
//
//    public void delete(String commentId, String username) {
//        UUID comment_uuid = UUID.fromString(commentId);
//        Comment comment = commentRepo.findById(comment_uuid)
//                .orElseThrow(() -> ClientErrors.commentNotFound(comment_uuid));
//
//        if (!comment.getAuthor().getUsername().equals(username)) {
//            throw ClientErrors.commentDeleteForbidden(comment_uuid);
//        }
//
//        commentRepo.delete(comment);
//    }
//
//    private CommentDto toDto(Comment comment) {
//        return new CommentDto(comment.getId(), comment.getContent(),
//                comment.getAuthor().getUsername(), comment.getPost().getId());
//    }
//}
