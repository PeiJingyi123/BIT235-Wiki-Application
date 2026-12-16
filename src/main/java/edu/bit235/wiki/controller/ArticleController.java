package edu.bit235.wiki.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.bit235.wiki.model.Article;
import edu.bit235.wiki.model.Category;
import edu.bit235.wiki.service.ArticleService;
import edu.bit235.wiki.service.CategoryService;

@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public ArticleController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "articles";
    }

    @GetMapping(params = "categoryId")
    public String listByCategory(@RequestParam Long categoryId, Model model) {
        Category category = categoryService.findById(categoryId).orElse(null);
        if (category == null) {
            return "redirect:/articles";
        }
        model.addAttribute("articles", articleService.findByCategory(category));
        model.addAttribute("selectedCategory", category);
        model.addAttribute("categories", categoryService.findAll());
        return "articles";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            return "redirect:/articles";
        }
        model.addAttribute("article", article);
        return "article-detail";
    }
}
