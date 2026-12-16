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
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    @GetMapping
    public String list(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);

        model.addAttribute("counts", categories.stream().collect(java.util.stream.Collectors.toMap(
                Category::getId, articleService::countByCategory)));
        return "categories";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id,
                         @RequestParam(required = false) String q,
                         Model model) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            return "redirect:/categories";
        }
        List<Article> articles = articleService.findByCategory(category);
        if (q != null && !q.isBlank()) {
            String needle = q.trim().toLowerCase();
            articles = articles.stream()
                    .filter(a -> a.getTitle().toLowerCase().contains(needle)
                            || a.getContent().toLowerCase().contains(needle)
                            || a.getCategory().getName().toLowerCase().contains(needle))
                    .toList();
        }
        model.addAttribute("category", category);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("articles", articles);
        model.addAttribute("q", q);
        return "category-detail";
    }
}
