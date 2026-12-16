package edu.bit235.wiki.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.bit235.wiki.model.Article;
import edu.bit235.wiki.model.Category;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    List<Article> findTop5ByOrderByCreatedAtDesc();

    List<Article> findByCategoryOrderByCreatedAtDesc(Category category);

    List<Article> findAllByOrderByCreatedAtDesc();

    long countByCategory(Category category);
}
