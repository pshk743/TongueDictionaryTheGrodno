package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.CategorySectionTypeDTO;
import com.autopay.tonguedictionarythegrodno.dto.SectionTypeDTO;
import com.autopay.tonguedictionarythegrodno.service.CategorySectionTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category-section-types")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CategorySectionTypeController {

    private final CategorySectionTypeService categorySectionTypeService;

    /**
     * Получить все типы секций для категории
     */
    @GetMapping
    public ResponseEntity<List<CategorySectionTypeDTO>> getSectionTypesByCategory(
            @RequestParam Integer categoryId) {
        return ResponseEntity.ok(categorySectionTypeService.getSectionTypesByCategory(categoryId));
    }

    /**
     * Получить только обязательные типы секций для категории
     */
    @GetMapping("/required")
    public ResponseEntity<List<CategorySectionTypeDTO>> getRequiredSectionTypesByCategory(
            @RequestParam Integer categoryId) {
        return ResponseEntity.ok(categorySectionTypeService.getRequiredSectionTypesByCategory(categoryId));
    }

    /**
     * Получить типы секций для категории в формате SectionTypeDTO
     * Используется при создании статьи для автоподстановки секций
     */
    @GetMapping("/section-types")
    public ResponseEntity<List<SectionTypeDTO>> getSectionTypeDTOsByCategory(
            @RequestParam Integer categoryId) {
        return ResponseEntity.ok(categorySectionTypeService.getSectionTypeDTOsByCategory(categoryId));
    }

    /**
     * Привязать тип секции к категории
     */
    @PostMapping
    public ResponseEntity<?> addSectionTypeToCategory(
            @RequestBody CategorySectionTypeDTO dto) {
        try {
            return ResponseEntity.ok(categorySectionTypeService.addSectionTypeToCategory(dto));
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("already linked")) {
                return ResponseEntity.status(409).body(e.getMessage());
            }
            throw e;
        }
    }

    /**
     * Обновить связь (порядок, обязательность)
     */
    @PutMapping("/{id}")
    public ResponseEntity<CategorySectionTypeDTO> updateCategorySectionType(
            @PathVariable Integer id,
            @RequestBody CategorySectionTypeDTO dto) {
        return ResponseEntity.ok(categorySectionTypeService.updateCategorySectionType(id, dto));
    }

    /**
     * Удалить связь типа секции с категорией
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeSectionTypeFromCategory(@PathVariable Integer id) {
        categorySectionTypeService.removeSectionTypeFromCategory(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Удалить все типы секций категории
     */
    @DeleteMapping("/by-category/{categoryId}")
    public ResponseEntity<Void> removeAllSectionTypesFromCategory(@PathVariable Integer categoryId) {
        categorySectionTypeService.removeAllSectionTypesFromCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}
