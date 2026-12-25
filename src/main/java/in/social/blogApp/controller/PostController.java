package in.social.blogApp.controller;

import in.social.blogApp.entity.CommentForm;
import in.social.blogApp.entity.Post;
import in.social.blogApp.entity.User;
import in.social.blogApp.service.PostService;
import in.social.blogApp.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/posts")
public class PostController {
    PostService postService;
    UserService userService;

    public PostController(PostService postService, UserService userService){
        this.postService = postService;
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public String getPostDetails(@PathVariable Long id, Model model, Authentication authentication) {

        Post post = postService.getPost(id);
        User user = userService.getLoggedInUser(authentication);

        model.addAttribute("post", post);
        model.addAttribute("canManage", postService.canManage(post, user));
        model.addAttribute("isOwner", postService.isOwner(post, user));
        model.addAttribute("commentForm", new CommentForm());

        return "viewpost";
    }

    @GetMapping("/new")
    public String createPost(Model model, Authentication authentication){
        User user = userService.getLoggedInUser(authentication);

        // the author field shows his own name (only admin can change it)
        Post post = new Post();
        post.setAuthor(user.getName());

        model.addAttribute("post", post);
        model.addAttribute("isEdit", false);
        model.addAttribute("isAdmin", user.isAdmin());
        return "addpost";
    }

    @GetMapping("/edit/{id}")
    public String editPost(@PathVariable Long id, Model model, Authentication authentication){
        Post post = postService.getPost(id);
        User user = userService.getLoggedInUser(authentication);
        checkCanManage(post, user);

        model.addAttribute("post", post);
        model.addAttribute("isEdit", true);
        model.addAttribute("isAdmin", user.isAdmin());
        return "addpost";
    }

    @PostMapping("/create")
    public String createPost(@ModelAttribute Post post,
                             @RequestParam String tagNames,
                             Authentication authentication
    ){
        User user = userService.getLoggedInUser(authentication);

        if (!user.isAdmin()) {
            post.setAuthor(user.getName());
        }

        postService.save(post, tagNames);

        return "redirect:/home";
    }

    @PostMapping("/update/{id}")
    public String updatePost(@PathVariable Long id,
                             @ModelAttribute Post post,
                             @RequestParam String tagNames,
                             Authentication authentication){
        Post existingPost = postService.getPost(id);
        User user = userService.getLoggedInUser(authentication);
        checkCanManage(existingPost, user);

        postService.update(id, post, tagNames, user.isAdmin());

        return "redirect:/home";
    }

    @PostMapping("/delete/{id}")
    public String deletePost(@PathVariable Long id, Authentication authentication){
        Post post = postService.getPost(id);
        User user = userService.getLoggedInUser(authentication);
        checkCanManage(post, user);

        postService.deletePost(id);

        return "redirect:/home";
    }

    private void checkCanManage(Post post, User user){
        if (!postService.canManage(post, user)) {
            throw new AccessDeniedException("You can not change this post");
        }
    }
}
