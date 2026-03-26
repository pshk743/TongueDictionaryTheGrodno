package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.ArticleDTO;
import com.autopay.tonguedictionarythegrodno.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
            Pageable pageable) {
        return ResponseEntity.ok(articleService.getPublishedArticles(languageId, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ArticleDTO>> searchArticles(
            @RequestParam Integer languageId,
            @RequestParam String query,
            Pageable pageable) {
        return ResponseEntity.ok(articleService.searchArticles(languageId, query, pageable));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ArticleDTO>> getArticlesByCategory(
            @RequestParam Integer languageId,
            @PathVariable Integer categoryId,
            Pageable pageable) {
        return ResponseEntity.ok(articleService.getArticlesByCategory(languageId, categoryId, pageable));
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ArticleDTO> getArticleBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(articleService.getArticleBySlug(slug));
    }

    @GetMapping("/by-language/{slug}")
    public ResponseEntity<ArticleDTO> getArticleByLanguageAndSlug(
            @PathVariable String slug,
            @RequestParam Integer languageId) {
        return ResponseEntity.ok(articleService.getArticleByLanguageAndSlug(languageId, slug));
    }

    @PostMapping
    public ResponseEntity<ArticleDTO> createArticle(@RequestBody ArticleDTO dto) {
        return ResponseEntity.ok(articleService.createArticle(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticleDTO> updateArticle(
            @PathVariable Integer id,
            @RequestBody ArticleDTO dto) {
        return ResponseEntity.ok(articleService.updateArticle(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Integer id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }
}
