package regionaltourism.culture.repository;

import regionaltourism.culture.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Integer> {
    Optional<Article> findBySlug(String slug);

    // Находит первую статью с данным slug (для fallback без языка)
    Optional<Article> findFirstBySlugAndStatus(String slug, String status);

    Page<Article> findByLanguageIdAndStatus(Integer languageId, String status, Pageable pageable);

    @Query("SELECT DISTINCT a FROM Article a LEFT JOIN a.tags t " +
            "WHERE a.language.id = :languageId AND a.status = 'published' " +
            "AND (LOWER(a.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(a.slug) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(t.name) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "ORDER BY a.createdAt DESC")
    Page<Article> searchByLanguageAndQuery(@Param("languageId") Integer languageId,
                                           @Param("query") String query,
                                           Pageable pageable);

    @Query("SELECT DISTINCT a FROM Article a JOIN a.tags t " +
            "WHERE a.language.id = :languageId AND a.status = 'published' " +
            "AND LOWER(t.name) = LOWER(:tagName) " +
            "ORDER BY a.createdAt DESC")
    Page<Article> findByLanguageAndTagName(@Param("languageId") Integer languageId,
                                           @Param("tagName") String tagName,
                                           Pageable pageable);

    @Query("SELECT DISTINCT a FROM Article a " +
            "JOIN a.categories c " +
            "WHERE a.language.id = :languageId AND a.status = 'published' " +
            "AND c.id = :categoryId " +
            "ORDER BY a.createdAt DESC")
    Page<Article> findByLanguageAndCategory(@Param("languageId") Integer languageId,
                                            @Param("categoryId") Integer categoryId,
                                            Pageable pageable);

    @Query("SELECT a FROM Article a WHERE a.language.id = :languageId AND a.slug = :slug")
    java.util.Optional<Article> findByLanguageAndSlug(@Param("languageId") Integer languageId,
                                                       @Param("slug") String slug);
    Optional<Article> findByLanguageIdAndSlugAndStatus(Integer languageId, String slug, String status);
}
