package regionaltourism.culture.service;

import regionaltourism.culture.api.dto.CategorySectionTypeDTO;
import regionaltourism.culture.api.dto.SectionTypeDTO;

import java.util.List;

/** Операции со связями категорий и типов разделов. */
public interface CategorySectionTypeService {

    /**
     * Возвращает типы разделов категории в заданном порядке.
     *
     * @param categoryId идентификатор категории
     * @return связи категории с типами разделов
     */
    List<CategorySectionTypeDTO> getSectionTypesByCategory(Integer categoryId);

    /**
     * Возвращает обязательные типы разделов категории.
     *
     * @param categoryId идентификатор категории
     * @return связи с обязательными типами разделов
     */
    List<CategorySectionTypeDTO> getRequiredSectionTypesByCategory(Integer categoryId);

    /**
     * Возвращает типы разделов категории без данных о связях.
     *
     * @param categoryId идентификатор категории
     * @return типы разделов категории
     */
    List<SectionTypeDTO> getSectionTypeDTOsByCategory(Integer categoryId);

    /**
     * Привязывает тип раздела к категории.
     *
     * @param dto данные связи, включая порядок и обязательность
     * @return созданная связь
     */
    CategorySectionTypeDTO addSectionTypeToCategory(CategorySectionTypeDTO dto);

    /**
     * Обновляет порядок и обязательность связи.
     *
     * @param id идентификатор связи
     * @param dto новые данные связи
     * @return обновлённая связь
     */
    CategorySectionTypeDTO updateCategorySectionType(Integer id, CategorySectionTypeDTO dto);

    /**
     * Удаляет связь категории с типом раздела.
     *
     * @param id идентификатор связи
     */
    void removeSectionTypeFromCategory(Integer id);

    /**
     * Удаляет все связи категории с типами разделов.
     *
     * @param categoryId идентификатор категории
     */
    void removeAllSectionTypesFromCategory(Integer categoryId);
}
