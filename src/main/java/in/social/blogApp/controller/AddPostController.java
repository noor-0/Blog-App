package in.social.blogApp.controller;

import in.social.blogApp.entity.Post;
import in.social.blogApp.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/addPost")
public class AddPostController {
    PostService addPostService;
    public AddPostController(PostService addPostService){
        this.addPostService = addPostService;
    }

    @GetMapping
    public String createPost(){
        return "addPost";
    }

    @PostMapping
    public String savePost(@ModelAttribute Post post){
        addPostService.save(post);

        return "redirect:/addPost";
    }

}
