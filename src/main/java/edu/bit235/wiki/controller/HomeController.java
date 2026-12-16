package edu.bit235.wiki.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import edu.bit235.wiki.service.ArticleService;
import edu.bit235.wiki.service.CategoryService;

@Controller
public class HomeController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public HomeController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping("/")
    public String home(Model model) {

        model.addAttribute("recentArticles", articleService.findRecent());
        model.addAttribute("categories", categoryService.findAll());
        return "home";
    }
}
