package in.social.blogApp.controller;

import in.social.blogApp.entity.Comment;
import in.social.blogApp.entity.CommentForm;
import in.social.blogApp.entity.User;
import in.social.blogApp.service.CommentService;
import in.social.blogApp.service.PostService;
import in.social.blogApp.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/comments")
public class CommentController {
    CommentService commentService;
    PostService postService;
    UserService userService;
    public CommentController(CommentService commentService, PostService postService, UserService userService){
        this.commentService = commentService;
        this.postService = postService;
        this.userService = userService;
    }

    @PostMapping("/add/{id}")
    public String addComment(@PathVariable Long id,
                             @ModelAttribute CommentForm commentForm) {

        commentService.addComment(id, commentForm);

        return "redirect:/posts/" + id;
    }

    @PostMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id, Authentication authentication) {

        checkPostOwner(id, authentication);

        Long postId = commentService.deleteComment(id);

        return "redirect:/posts/" + postId;
    }

    @PostMapping("/update/{id}")
    public String updateComment(@PathVariable Long id,
                                @RequestParam String comment,
                                Authentication authentication) {

        checkPostOwner(id, authentication);

        Long postId = commentService.updateComment(id, comment);

        return "redirect:/posts/" + postId;
    }

    private void checkPostOwner(Long commentId, Authentication authentication) {
        Comment comment = commentService.getComment(commentId);
        User user = userService.getLoggedInUser(authentication);

        if (!postService.isOwner(comment.getPost(), user)) {
            throw new AccessDeniedException("You can not change this comment");
        }
    }

}
