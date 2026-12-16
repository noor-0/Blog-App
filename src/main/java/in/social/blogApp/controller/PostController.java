package in.social.blogApp.controller;

import in.social.blogApp.entity.Post;
import in.social.blogApp.entity.Tag;
import in.social.blogApp.service.PostService;
import jakarta.persistence.Table;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Controller
@RequestMapping("/posts")
public class PostController {
    PostService postService;
    public PostController(PostService postService){
        this.postService = postService;
    }

    @GetMapping("/new")
    public String createPost(Model model){
        model.addAttribute("post", new Post());
        model.addAttribute("isEdit", false);
        return "addPost";
    }

    @GetMapping("/edit/{id}")
    public String editPost(@PathVariable Long id, Model model){
        Post post = postService.getPost(id);
        model.addAttribute("post", post);
        model.addAttribute("isEdit", true);
        return "addPost";
    }

    @PostMapping("/create")
    public String createPost(@ModelAttribute Post post,
                             @RequestParam String tagNames
    ){
        postService.save(post, tagNames);

        return "redirect:/home";
    }

    @Transactional
    @PostMapping("/update/{id}")
    public String updatePost(@PathVariable Long id, @ModelAttribute Post post, @RequestParam String tagNames){
        Set<Tag> tags = postService.saveTags(tagNames);
        post.setTags(tags);
        Post existingPost = postService.getPost(id);
        postMapping(existingPost, post);

        return "redirect:/home";
    }

    @GetMapping("delete/{id}")
    public String deletePost(@PathVariable Long id){
        postService.deletePost(id);

        return "redirect:/home";
    }

    private void postMapping(Post existingPost, Post newPost){
        existingPost.setExcerpt(newPost.getExcerpt());
        existingPost.setUpdated_at(newPost.getUpdated_at());
        existingPost.setPublished_at(newPost.getUpdated_at());
        existingPost.setCreated_at(newPost.getCreated_at());
        existingPost.setAuthor(newPost.getAuthor());
        existingPost.setContent(newPost.getContent());
        existingPost.setTitle(newPost.getTitle());
        existingPost.setTags(newPost.getTags());
    }
}
