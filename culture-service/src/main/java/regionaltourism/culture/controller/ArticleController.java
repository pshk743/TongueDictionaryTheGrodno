package regionaltourism.culture.controller;

import regionaltourism.culture.api.dto.ArticleDTO;
import regionaltourism.culture.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public ResponseEntity<Page<ArticleDTO>> getArticles(
            @RequestParam Integer languageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.getPublishedArticles(languageId, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ArticleDTO>> searchArticles(
            @RequestParam Integer languageId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.searchArticles(languageId, query, pageable));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ArticleDTO>> getArticlesByCategory(
            @RequestParam Integer languageId,
            @PathVariable Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.getArticlesByCategory(languageId, categoryId, pageable));
    }

    @GetMapping("/tag")
    public ResponseEntity<Page<ArticleDTO>> getArticlesByTag(
            @RequestParam Integer languageId,
            @RequestParam String tagName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.getArticlesByTag(languageId, tagName, pageable));
    }

    @GetMapping("/by-language/{slug}")
    public ResponseEntity<ArticleDTO> getArticleByLanguageAndSlug(
            @PathVariable String slug,
            @RequestParam Integer languageId) {
        return ResponseEntity.ok(articleService.getArticleByLanguageAndSlug(languageId, slug));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ArticleDTO> getArticleBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(articleService.getArticleBySlug(slug));
    }
}
