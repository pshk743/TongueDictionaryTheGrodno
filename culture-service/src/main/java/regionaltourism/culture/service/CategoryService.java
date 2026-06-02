package regionaltourism.culture.service;

import regionaltourism.culture.api.dto.CategoryDTO;

import java.util.List;

/** Операции с категориями городского словаря. */
public interface CategoryService {

    /**
     * Возвращает корневые категории на выбранном языке.
     *
     * @param languageId идентификатор языка
     * @return список корневых категорий
     */
    List<CategoryDTO> getRootCategories(Integer languageId);

    /**
     * Возвращает все категории на выбранном языке.
     *
     * @param languageId идентификатор языка
     * @return список категорий
     */
    List<CategoryDTO> getAllCategories(Integer languageId);

    /**
     * Находит категорию по идентификатору.
     *
     * @param id идентификатор категории
     * @return найденная категория
     */
    CategoryDTO getCategoryById(Integer id);

    /**
     * Создаёт категорию.
     *
     * @param dto данные новой категории
     * @return созданная категория
     */
    CategoryDTO createCategory(CategoryDTO dto);

    /**
     * Обновляет категорию.
     *
     * @param id идентификатор категории
     * @param dto новые данные категории
     * @return обновлённая категория
     */
    CategoryDTO updateCategory(Integer id, CategoryDTO dto);

    /**
     * Удаляет категорию по идентификатору.
     *
     * @param id идентификатор категории
     */
    void deleteCategory(Integer id);
}
