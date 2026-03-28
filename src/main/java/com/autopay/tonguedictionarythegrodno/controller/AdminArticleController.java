package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.ArticleDTO;
import com.autopay.tonguedictionarythegrodno.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminArticleController {
    private final ArticleService articleService;

    @GetMapping
    public ResponseEntity<Page<ArticleDTO>> getAllArticles(Pageable pageable) {
        return ResponseEntity.ok(articleService.getAllArticles(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArticleDTO> getArticle(@PathVariable Integer id) {
        return ResponseEntity.ok(articleService.getArticleById(id));
    }

    @PostMapping
    public ResponseEntity<ArticleDTO> createArticle(@RequestBody ArticleDTO dto) {
        System.out.println("Creating article: " + dto.getTitle());
        ArticleDTO created = articleService.createArticle(dto);
        System.out.println("Article created with ID: " + created.getId());
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ArticleDTO> updateArticle(
            @PathVariable Integer id,
            @RequestBody ArticleDTO dto) {
        return ResponseEntity.ok(articleService.updateArticle(id, dto));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ArticleDTO> updateStatus(
            @PathVariable Integer id,
            @RequestParam String status) {
        if (!java.util.Set.of("draft", "published", "archived").contains(status)) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(articleService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Integer id) {
        articleService.deleteArticle(id);
        return ResponseEntity.noContent().build();
    }
}

