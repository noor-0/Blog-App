package in.social.blogApp.controller;

import in.social.blogApp.entity.User;
import in.social.blogApp.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class UserController {
    private UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(){
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model){
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String createUser(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             Model model){
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        model.addAttribute("user", user);

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            return "register";
        }

        if (userService.emailExists(email) || userService.nameExists(name)) {
            model.addAttribute("error", "Name or email is already used.");
            return "register";
        }

        user.setPassword(password);
        userService.createUser(user);

        return "redirect:/login";
    }
}
