package edu.bit235.wiki.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import edu.bit235.wiki.model.Article;
import edu.bit235.wiki.model.Category;
import edu.bit235.wiki.repository.ArticleRepository;
import edu.bit235.wiki.repository.CategoryRepository;

@Service
public class ArticleService {

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleService(ArticleRepository articleRepository, CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Article> findRecent() {
        return articleRepository.findTop5ByOrderByCreatedAtDesc();
    }

    public List<Article> findAll() {
        return articleRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Article> findByCategory(Category category) {
        return articleRepository.findByCategoryOrderByCreatedAtDesc(category);
    }

    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    public long countByCategory(Category category) {
        return articleRepository.countByCategory(category);
    }

    public Article create(String title, String content, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        Article article = new Article(title.trim(), content.trim(), category);
        return articleRepository.save(article);
    }

    public Article update(Long id, String title, String content, Long categoryId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Article not found: " + id));
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        article.setTitle(title.trim());
        article.setContent(content.trim());
        article.setCategory(category);
        return articleRepository.save(article);
    }

    public void deleteById(Long id) {
        articleRepository.deleteById(id);
    }

    public boolean isValidArticle(String title, String content) {
        return title != null && !title.isBlank()
                && content != null && !content.isBlank();
    }
}
