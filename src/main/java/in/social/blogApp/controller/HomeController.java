package in.social.blogApp.controller;

import in.social.blogApp.entity.Post;
import in.social.blogApp.service.HomeService;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/home")
public class HomeController {
    HomeService homeService;

    public HomeController(HomeService homeService){
        this.homeService = homeService;
    }

    @GetMapping
    public String home(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) List<String> authors,
            @RequestParam(required = false) List<String> tags,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(required = false) String sortOrder,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        Page<Post> posts = homeService.getPosts(
                keyword, authors, tags, fromDate, toDate, sortOrder, page);

        model.addAttribute("authors", homeService.getAllAuthors());
        model.addAttribute("allTags", homeService.getAllTags());
        model.addAttribute("posts", posts);

        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedAuthors", authors);
        model.addAttribute("selectedTags", tags);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("sortOrder", sortOrder);

        return "home";
    }
}
