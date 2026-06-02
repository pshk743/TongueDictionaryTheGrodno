package regionaltourism.culture.service.impl;

import regionaltourism.culture.service.CategoryService;

import regionaltourism.culture.api.dto.CategoryDTO;
import regionaltourism.culture.entity.Category;
import regionaltourism.culture.entity.Language;
import regionaltourism.culture.repository.CategoryRepository;
import regionaltourism.culture.repository.LanguageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final LanguageRepository languageRepository;

    @Override
    public List<CategoryDTO> getRootCategories(Integer languageId) {
        return categoryRepository.findByLanguageIdAndParentIsNull(languageId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategoryDTO> getAllCategories(Integer languageId) {
        return categoryRepository.findByLanguageId(languageId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CategoryDTO getCategoryById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
        return convertToDTO(category);
    }

    @Override
    public CategoryDTO createCategory(CategoryDTO dto) {
        Integer languageId = dto.getLanguageId() != null ? dto.getLanguageId() : 1;
        Language language = languageRepository.findById(languageId)
                .orElseThrow(() -> new RuntimeException("Language not found: " + languageId));

        Category category = new Category();
        category.setLanguage(language);
        category.setName(dto.getName());
        category.setCode(dto.getCode());
        category.setDescription(dto.getDescription());

        // Поддержка родительской категории
        if (dto.getParentId() != null) {
            Category parent = categoryRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found: " + dto.getParentId()));
            category.setParent(parent);
        }

        return convertToDTO(categoryRepository.save(category));
    }

    @Override
    public CategoryDTO updateCategory(Integer id, CategoryDTO dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));

        if (dto.getName() != null) category.setName(dto.getName());
        if (dto.getCode() != null) category.setCode(dto.getCode());
        // Описание обновляем всегда (может быть пустым)
        category.setDescription(dto.getDescription());

        // parentId: если передан — устанавливаем, если null — сбрасываем в корень
        if (dto.getParentId() != null) {
            if (dto.getParentId().equals(id)) {
                throw new RuntimeException("Category cannot be its own parent");
            }
            // Проверяем что не создаём цикл (parent не является потомком текущей)
            if (isDescendant(id, dto.getParentId())) {
                throw new RuntimeException("Cannot set a descendant as parent (circular reference)");
            }
            Category parent = categoryRepository.findById(dto.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent category not found: " + dto.getParentId()));
            category.setParent(parent);
        } else {
            category.setParent(null);
        }

        return convertToDTO(categoryRepository.save(category));
    }

    /**
     * Проверяет, является ли candidateId потомком categoryId
     */
    private boolean isDescendant(Integer categoryId, Integer candidateId) {
        Category candidate = categoryRepository.findById(candidateId).orElse(null);
        while (candidate != null && candidate.getParent() != null) {
            if (candidate.getParent().getId().equals(categoryId)) return true;
            candidate = candidate.getParent();
        }
        return false;
    }

    @Override
    public void deleteCategory(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
        // Каскадное удаление подкатегорий через CascadeType.ALL на children
        categoryRepository.delete(category);
    }

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setLanguageId(category.getLanguage().getId());
        dto.setName(category.getName());
        dto.setCode(category.getCode());
        dto.setDescription(category.getDescription());
        dto.setParentId(category.getParent() != null ? category.getParent().getId() : null);
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            dto.setChildren(category.getChildren().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }
}
