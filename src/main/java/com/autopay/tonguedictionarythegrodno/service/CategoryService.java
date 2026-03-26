package com.autopay.tonguedictionarythegrodno.service;

import com.autopay.tonguedictionarythegrodno.dto.CategoryDTO;
import com.autopay.tonguedictionarythegrodno.entity.Category;
import com.autopay.tonguedictionarythegrodno.entity.Language;
import com.autopay.tonguedictionarythegrodno.repository.CategoryRepository;
import com.autopay.tonguedictionarythegrodno.repository.LanguageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final LanguageRepository languageRepository;

    public List<CategoryDTO> getRootCategories(Integer languageId) {
        return categoryRepository.findByLanguageIdAndParentIsNull(languageId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CategoryDTO> getAllCategories(Integer languageId) {
        return categoryRepository.findByLanguageId(languageId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CategoryDTO createCategory(CategoryDTO dto) {
        Integer languageId = dto.getLanguageId() != null ? dto.getLanguageId() : 1;
        Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new RuntimeException("Language not found"));

        Category category = new Category();
        category.setLanguage(language);
        category.setName(dto.getName());
        category.setCode(dto.getCode());
        category.setDescription(dto.getDescription());

        Category saved = categoryRepository.save(category);
        return convertToDTO(saved);
    }

    public void deleteCategory(Integer id) {
        categoryRepository.deleteById(id);
    }

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setLanguageId(category.getLanguage().getId());
        dto.setName(category.getName());
        dto.setCode(category.getCode());
        dto.setDescription(category.getDescription());
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            dto.setChildren(category.getChildren().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }
}
