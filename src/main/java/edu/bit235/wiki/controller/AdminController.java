package edu.bit235.wiki.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import edu.bit235.wiki.model.Admin;
import edu.bit235.wiki.model.Article;
import edu.bit235.wiki.model.Category;
import edu.bit235.wiki.service.AdminService;
import edu.bit235.wiki.service.ArticleService;
import edu.bit235.wiki.service.CategoryService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;
    private final AdminService adminService;

    public AdminController(ArticleService articleService, CategoryService categoryService,
                           AdminService adminService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
        this.adminService = adminService;
    }

    @GetMapping
    public String dashboard(@RequestParam(required = false) String saved, Model model) {
        model.addAttribute("articles", articleService.findAll());
        if ("created".equals(saved)) {
            model.addAttribute("notice", "Article created successfully.");
        } else if ("updated".equals(saved)) {
            model.addAttribute("notice", "Article updated successfully.");
        } else if ("deleted".equals(saved)) {
            model.addAttribute("notice", "Article deleted successfully.");
        }
        return "admin/dashboard";
    }

    @GetMapping("/articles/new")
    public String newArticleForm(Model model) {
        model.addAttribute("article", new Article());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/article-form";
    }

    @PostMapping("/articles/new")
    public String confirmNewArticle(@RequestParam String title,
                                    @RequestParam String content,
                                    @RequestParam Long categoryId,
                                    Model model) {
        if (!articleService.isValidArticle(title, content)) {
            model.addAttribute("formError", "Title and content are required.");
            model.addAttribute("article", new Article(title, content, null));
            model.addAttribute("categories", categoryService.findAll());
            return "admin/article-form";
        }
        Category category = categoryService.findById(categoryId).orElse(null);
        if (category == null) {
            model.addAttribute("formError", "Please choose a valid category.");
            model.addAttribute("article", new Article(title, content, null));
            model.addAttribute("categories", categoryService.findAll());
            return "admin/article-form";
        }
        model.addAttribute("title", title.trim());
        model.addAttribute("content", content.trim());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categoryName", category.getName());
        return "admin/article-confirm";
    }

    @PostMapping("/articles/save")
    public String saveArticle(@RequestParam String title,
                              @RequestParam String content,
                              @RequestParam Long categoryId) {
        articleService.create(title, content, categoryId);
        return "redirect:/admin?saved=created";
    }

    @GetMapping("/articles/{id}/edit")
    public String editArticleForm(@PathVariable Long id, Model model) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            return "redirect:/admin";
        }
        model.addAttribute("article", article);
        model.addAttribute("categories", categoryService.findAll());
        return "admin/article-form";
    }

    @PostMapping("/articles/{id}/edit")
    public String confirmEditArticle(@PathVariable Long id,
                                     @RequestParam String title,
                                     @RequestParam String content,
                                     @RequestParam Long categoryId,
                                     Model model) {
        if (!articleService.isValidArticle(title, content)) {
            model.addAttribute("formError", "Title and content are required.");
            model.addAttribute("article", new Article(title, content, null));
            model.addAttribute("categories", categoryService.findAll());
            return "admin/article-form";
        }
        Category category = categoryService.findById(categoryId).orElse(null);
        if (category == null) {
            model.addAttribute("formError", "Please choose a valid category.");
            model.addAttribute("article", new Article(title, content, null));
            model.addAttribute("categories", categoryService.findAll());
            return "admin/article-form";
        }
        model.addAttribute("id", id);
        model.addAttribute("title", title.trim());
        model.addAttribute("content", content.trim());
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categoryName", category.getName());
        return "admin/article-confirm";
    }

    @PostMapping("/articles/{id}/update")
    public String updateArticle(@PathVariable Long id,
                                @RequestParam String title,
                                @RequestParam String content,
                                @RequestParam Long categoryId) {
        articleService.update(id, title, content, categoryId);
        return "redirect:/admin?saved=updated";
    }

    @GetMapping("/articles/delete")
    public String deleteArticlesPage(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "admin/article-delete-list";
    }

    @GetMapping("/articles/{id}/delete")
    public String confirmDeleteArticle(@PathVariable Long id, Model model) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            return "redirect:/admin";
        }
        model.addAttribute("article", article);
        return "admin/article-delete";
    }

    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id) {
        articleService.deleteById(id);
        return "redirect:/admin?saved=deleted";
    }

    @GetMapping("/categories")
    public String manageCategories(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("counts", categories.stream().collect(java.util.stream.Collectors.toMap(
                Category::getId, articleService::countByCategory)));
        return "admin/categories";
    }

    @GetMapping("/categories/new")
    public String newCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/category-form";
    }

    @PostMapping("/categories/new")
    public String confirmNewCategory(@RequestParam String name,
                                     @RequestParam(required = false) String description,
                                     Model model) {
        if (!categoryService.isValidName(name)) {
            model.addAttribute("formError", "Category name must be at least 2 characters.");
            model.addAttribute("category", new Category(name, description));
            return "admin/category-form";
        }
        model.addAttribute("name", name.trim());
        model.addAttribute("description", description == null ? "" : description.trim());
        return "admin/category-confirm";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@RequestParam String name,
                               @RequestParam(required = false) String description,
                               Model model) {
        if (!categoryService.isValidName(name)) {
            model.addAttribute("formError", "Category name must be at least 2 characters.");
            model.addAttribute("category", new Category(name, description));
            return "admin/category-form";
        }
        categoryService.save(name, description);
        return "redirect:/admin/categories?created=1";
    }

    @GetMapping("/categories/{id}/delete")
    public String confirmDeleteCategory(@PathVariable Long id, Model model) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            return "redirect:/admin/categories";
        }
        long count = articleService.countByCategory(category);
        model.addAttribute("category", category);
        model.addAttribute("articleCount", count);
        return "admin/category-delete";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id) {

        Category category = categoryService.findById(id).orElse(null);
        if (category != null && articleService.countByCategory(category) == 0) {
            categoryService.deleteById(id);
            return "redirect:/admin/categories?deleted=1";
        }
        return "redirect:/admin/categories?error=notempty";
    }

    @GetMapping("/users")
    public String manageAccounts(Model model) {
        model.addAttribute("admins", adminService.findAll());
        return "admin/accounts";
    }

    @GetMapping("/register")
    public String addAdminForm(Model model) {
        model.addAttribute("admin", new Admin());
        return "admin/account-form";
    }

    @PostMapping("/register")
    public String addAdmin(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam("confirmPassword") String confirmPassword,
                           Model model) {
        String error = adminService.register(username, password, confirmPassword);
        if (error != null) {
            model.addAttribute("formError", error);
            model.addAttribute("username", username);
            return "admin/account-form";
        }
        return "redirect:/admin/users?created=1";
    }

    @GetMapping("/users/{id}/delete")
    public String confirmDeleteAdmin(@PathVariable Long id, Model model) {
        Admin admin = adminService.findById(id).orElse(null);
        if (admin == null) {
            return "redirect:/admin/users";
        }
        model.addAttribute("admin", admin);
        return "admin/account-delete";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteAdmin(@PathVariable Long id) {
        adminService.deleteById(id);
        return "redirect:/admin/users?deleted=1";
    }
}
