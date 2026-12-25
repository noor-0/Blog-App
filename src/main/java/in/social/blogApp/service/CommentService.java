package in.social.blogApp.service;

import in.social.blogApp.entity.Comment;
import in.social.blogApp.entity.CommentForm;
import in.social.blogApp.entity.Post;
import in.social.blogApp.respository.CommentRepository;
import in.social.blogApp.respository.PostRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository commentRepository,
                          PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
    }

    public Comment addComment(Long postId, CommentForm commentForm) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        Comment comment = new Comment();
        comment.setName(commentForm.getName());
        comment.setEmail(commentForm.getEmail());
        comment.setComment(commentForm.getComment());
        comment.setCreated_at(Instant.now());
        comment.setUpdated_at(Instant.now());

        post.addComment(comment);

        return commentRepository.save(comment);
    }

    public Comment getComment(Long id) {

        return commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
    }

    public Long deleteComment(Long id) {

        Comment comment = getComment(id);

        Long postId = comment.getPost().getId();

        commentRepository.delete(comment);

        return postId;
    }

    @Transactional
    public Long updateComment(Long id, String commentText) {

        Comment existingComment = getComment(id);

        existingComment.setComment(commentText);
        existingComment.setUpdated_at(Instant.now());

        return existingComment.getPost().getId();
    }
}
