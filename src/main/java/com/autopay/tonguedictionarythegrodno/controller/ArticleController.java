package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.ArticleDTO;
import com.autopay.tonguedictionarythegrodno.service.ArticleService;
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

    /**
     * Список опубликованных статей по языку
     * GET /api/articles?languageId=1&page=0&size=10
     */
    @GetMapping
    public ResponseEntity<Page<ArticleDTO>> getArticles(
            @RequestParam Integer languageId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.getPublishedArticles(languageId, pageable));
    }

    /**
     * Поиск статей
     * GET /api/articles/search?languageId=1&query=текст
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ArticleDTO>> searchArticles(
            @RequestParam Integer languageId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.searchArticles(languageId, query, pageable));
    }

    /**
     * Статьи по категории
     * GET /api/articles/category/1?languageId=1
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Page<ArticleDTO>> getArticlesByCategory(
            @RequestParam Integer languageId,
            @PathVariable Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.getArticlesByCategory(languageId, categoryId, pageable));
    }

    /**
     * Статьи по тегу
     * GET /api/articles/tag?languageId=1&tagName=гродно&page=0&size=10
     */
    @GetMapping("/tag")
    public ResponseEntity<Page<ArticleDTO>> getArticlesByTag(
            @RequestParam Integer languageId,
            @RequestParam String tagName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(articleService.getArticlesByTag(languageId, tagName, pageable));
    }

    /**
     * Статья по slug + язык — основной метод для фронтенда
     * GET /api/articles/by-language/my-slug?languageId=1
     */
    @GetMapping("/by-language/{slug}")
    public ResponseEntity<ArticleDTO> getArticleByLanguageAndSlug(
            @PathVariable String slug,
            @RequestParam Integer languageId) {
        return ResponseEntity.ok(articleService.getArticleByLanguageAndSlug(languageId, slug));
    }

    /**
     * Статья по slug без языка (fallback — берёт первую найденную)
     * GET /api/articles/slug/my-slug
     */
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ArticleDTO> getArticleBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(articleService.getArticleBySlug(slug));
    }
}
