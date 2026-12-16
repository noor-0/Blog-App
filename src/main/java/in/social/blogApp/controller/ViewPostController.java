package in.social.blogApp.controller;

import in.social.blogApp.entity.Post;
import in.social.blogApp.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/posts")
public class ViewPostController {
    PostService postService;
    public ViewPostController(PostService postService){
        this.postService = postService;
    }

    @GetMapping("/{id}")
    public String getPostDetails(@PathVariable Long id, Model model){
        Post post = postService.getPost(id);
        model.addAttribute("post", post);
        return "viewPost";
    }
}
