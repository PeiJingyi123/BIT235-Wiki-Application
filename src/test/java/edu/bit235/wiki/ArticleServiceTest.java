package edu.bit235.wiki;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.bit235.wiki.model.Article;
import edu.bit235.wiki.model.Category;
import edu.bit235.wiki.service.ArticleService;
import edu.bit235.wiki.service.CategoryService;

@SpringBootTest
@Transactional
class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CategoryService categoryService;

    @Test
    void createArticleLinksItToCategoryAndCanBeFoundAgain() {
        Category category = categoryService.findAll().get(0);

        Article created = articleService.create(
                "JUnit Test Article",
                "This body text is long enough to be a valid article for the test.",
                category.getId());

        assertNotNull(created.getId(), "Saved article should get an id from the database");
        assertEquals("JUnit Test Article", created.getTitle());
        assertEquals(category.getId(), created.getCategory().getId(),
                "Article must belong to the chosen category");

        Optional<Article> found = articleService.findById(created.getId());
        assertTrue(found.isPresent(), "Article should be retrievable from the repository");
        assertEquals("JUnit Test Article", found.get().getTitle());

        List<Article> inCategory = articleService.findByCategory(category);
        assertTrue(inCategory.stream().anyMatch(a -> a.getId().equals(created.getId())));
    }

    @Test
    void articlePreviewIsLimitedAndValidationRejectsEmptyInput() {
        Category category = categoryService.findAll().get(0);
        Article article = new Article("Title", "A".repeat(300), category);

        assertEquals(143, article.getPreview(140).length());
        assertTrue(article.getPreview(140).endsWith("..."));

        assertFalse(articleService.isValidArticle("   ", "valid body"));
        assertFalse(articleService.isValidArticle("Valid title", ""));
        assertTrue(articleService.isValidArticle("Valid title", "Valid body"));
    }
}
