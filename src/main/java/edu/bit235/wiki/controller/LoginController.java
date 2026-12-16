package edu.bit235.wiki.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.bit235.wiki.config.AdminAuthInterceptor;
import edu.bit235.wiki.service.AdminService;
import edu.bit235.wiki.service.ArticleService;
import edu.bit235.wiki.service.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    public static final String SESSION_USER = "loggedInUser";

    private final AdminService adminService;
    private final UserService userService;
    private final ArticleService articleService;

    public LoginController(AdminService adminService, UserService userService, ArticleService articleService) {
        this.adminService = adminService;
        this.userService = userService;
        this.articleService = articleService;
    }

    @GetMapping("/login")
    public String showLogin(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String required,
                            @RequestParam(required = false) String registered,
                            Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Incorrect username or password. Please try again.");
        }
        if (required != null) {
            model.addAttribute("loginError", "Please log in to continue.");
        }
        if (registered != null) {
            model.addAttribute("loginNotice", "Your account has been created. You can log in now.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        if (userService.authenticate(username, password)) {
            session.setAttribute(SESSION_USER, username.trim());
            return "redirect:/user/welcome";
        }
        model.addAttribute("loginError", "Incorrect username or password. Please try again.");
        model.addAttribute("username", username);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?loggedOut=1";
    }

    @GetMapping("/admin/login")
    public String showAdminLogin(@RequestParam(required = false) String error,
                                 @RequestParam(required = false) String required,
                                 Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Incorrect username or password. Please try again.");
        }
        if (required != null) {
            model.addAttribute("loginError", "Please log in to access the admin console.");
        }
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String processAdminLogin(@RequestParam String username,
                                    @RequestParam String password,
                                    HttpSession session,
                                    Model model) {
        if (adminService.authenticate(username, password)) {
            session.setAttribute(AdminAuthInterceptor.SESSION_USER, username.trim());
            return "redirect:/admin/welcome";
        }
        model.addAttribute("loginError", "Incorrect username or password. Please try again.");
        model.addAttribute("username", username);
        return "admin/login";
    }

    @GetMapping("/admin/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login?loggedOut=1";
    }

    @GetMapping("/user/welcome")
    public String userWelcome(HttpSession session, Model model) {
        Object name = session.getAttribute(SESSION_USER);
        if (name == null) {
            return "redirect:/login?required=1";
        }
        model.addAttribute("displayName", name);
        model.addAttribute("recentArticles", articleService.findRecent());
        return "user-welcome";
    }

    @GetMapping("/admin/welcome")
    public String adminWelcome(HttpSession session, Model model) {
        Object name = session.getAttribute(AdminAuthInterceptor.SESSION_USER);
        if (name == null) {
            return "redirect:/admin/login?required=1";
        }
        model.addAttribute("displayName", name);
        model.addAttribute("recentArticles", articleService.findRecent());
        return "admin/welcome";
    }
}
