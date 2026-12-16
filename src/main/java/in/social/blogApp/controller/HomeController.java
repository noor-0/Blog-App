package in.social.blogApp.controller;

import in.social.blogApp.entity.Post;
import in.social.blogApp.service.HomeService;
import in.social.blogApp.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/home")
public class HomeController {
    HomeService homeService;
    PostService postService;

    public HomeController(HomeService homeService, PostService postService){
        this.homeService = homeService;
        this.postService = postService;
    }

    @GetMapping
    public String getHomePage(Model model){
        List<Post> posts = postService.getAllPosts();
        model.addAttribute("posts", posts);
        return "home";
    }
}
