package regionaltourism.culture.service.impl;

import regionaltourism.culture.service.CategorySectionTypeService;

import regionaltourism.culture.api.dto.CategorySectionTypeDTO;
import regionaltourism.culture.api.dto.SectionTypeDTO;
import regionaltourism.culture.entity.Category;
import regionaltourism.culture.entity.CategorySectionType;
import regionaltourism.culture.entity.SectionType;
import regionaltourism.culture.repository.CategoryRepository;
import regionaltourism.culture.repository.CategorySectionTypeRepository;
import regionaltourism.culture.repository.SectionTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CategorySectionTypeServiceImpl implements CategorySectionTypeService {

    private final CategorySectionTypeRepository categorySectionTypeRepository;
    private final CategoryRepository categoryRepository;
    private final SectionTypeRepository sectionTypeRepository;

    /**
     * Получить все типы секций для категории
     */
    @Override
    public List<CategorySectionTypeDTO> getSectionTypesByCategory(Integer categoryId) {
        return categorySectionTypeRepository
                .findByCategoryIdOrderByOrderNum(categoryId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Получить только обязательные типы секций для категории
     */
    @Override
    public List<CategorySectionTypeDTO> getRequiredSectionTypesByCategory(Integer categoryId) {
        return categorySectionTypeRepository
                .findByCategoryIdAndIsRequiredTrueOrderByOrderNum(categoryId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Получить типы секций для категории в виде SectionTypeDTO (для использования при создании статьи)
     */
    @Override
    public List<SectionTypeDTO> getSectionTypeDTOsByCategory(Integer categoryId) {
        return categorySectionTypeRepository
                .findByCategoryIdOrderByOrderNum(categoryId)
                .stream()
                .map(cst -> {
                    SectionType st = cst.getSectionType();
                    return new SectionTypeDTO(
                            st.getId(),
                            st.getCode(),
                            st.getLanguage().getId(),
                            st.getName(),
                            null
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Привязать тип секции к категории
     */
    @Override
    public CategorySectionTypeDTO addSectionTypeToCategory(CategorySectionTypeDTO dto) {
        if (categorySectionTypeRepository.existsByCategoryIdAndSectionTypeId(
                dto.getCategoryId(), dto.getSectionTypeId())) {
            throw new RuntimeException("SectionType already linked to this category");
        }

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCategoryId()));
        SectionType sectionType = sectionTypeRepository.findById(dto.getSectionTypeId())
                .orElseThrow(() -> new RuntimeException("SectionType not found: " + dto.getSectionTypeId()));

        CategorySectionType cst = new CategorySectionType();
        cst.setCategory(category);
        cst.setSectionType(sectionType);
        cst.setOrderNum(dto.getOrderNum() != null ? dto.getOrderNum() : 0);
        cst.setIsRequired(dto.getIsRequired() != null ? dto.getIsRequired() : false);

        return convertToDTO(categorySectionTypeRepository.save(cst));
    }

    /**
     * Обновить связь (порядок, обязательность)
     */
    @Override
    public CategorySectionTypeDTO updateCategorySectionType(Integer id, CategorySectionTypeDTO dto) {
        CategorySectionType cst = categorySectionTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("CategorySectionType not found: " + id));

        if (dto.getOrderNum() != null) cst.setOrderNum(dto.getOrderNum());
        if (dto.getIsRequired() != null) cst.setIsRequired(dto.getIsRequired());

        return convertToDTO(categorySectionTypeRepository.save(cst));
    }

    /**
     * Удалить связь типа секции с категорией
     */
    @Override
    public void removeSectionTypeFromCategory(Integer id) {
        categorySectionTypeRepository.deleteById(id);
    }

    /**
     * Удалить все типы секций категории
     */
    @Override
    public void removeAllSectionTypesFromCategory(Integer categoryId) {
        categorySectionTypeRepository.deleteByCategoryId(categoryId);
    }

    private CategorySectionTypeDTO convertToDTO(CategorySectionType cst) {
        return new CategorySectionTypeDTO(
                cst.getId(),
                cst.getCategory().getId(),
                cst.getCategory().getName(),
                cst.getSectionType().getId(),
                cst.getSectionType().getName(),
                cst.getOrderNum(),
                cst.getIsRequired()
        );
    }
}
