package regionaltourism.culture.service;

import regionaltourism.culture.api.dto.ArticleDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Операции с материалами городского словаря. */
public interface ArticleService {

    /**
     * Возвращает страницу всех материалов, включая черновики.
     *
     * @param pageable параметры страницы и сортировки
     * @return страница материалов
     */
    Page<ArticleDTO> getAllArticles(Pageable pageable);

    /**
     * Возвращает страницу опубликованных материалов на выбранном языке.
     *
     * @param languageId идентификатор языка
     * @param pageable параметры страницы и сортировки
     * @return страница опубликованных материалов
     */
    Page<ArticleDTO> getPublishedArticles(Integer languageId, Pageable pageable);

    /**
     * Находит материал по идентификатору.
     *
     * @param id идентификатор материала
     * @return найденный материал
     */
    ArticleDTO getArticleById(Integer id);

    /**
     * Ищет опубликованные материалы по заголовку, адресу или тегу.
     *
     * @param languageId идентификатор языка
     * @param query текст поиска
     * @param pageable параметры страницы и сортировки
     * @return страница подходящих материалов
     */
    Page<ArticleDTO> searchArticles(Integer languageId, String query, Pageable pageable);

    /**
     * Возвращает опубликованные материалы выбранной категории.
     *
     * @param languageId идентификатор языка
     * @param categoryId идентификатор категории
     * @param pageable параметры страницы и сортировки
     * @return страница материалов категории
     */
    Page<ArticleDTO> getArticlesByCategory(Integer languageId, Integer categoryId, Pageable pageable);

    /**
     * Возвращает опубликованные материалы с выбранным тегом.
     *
     * @param languageId идентификатор языка
     * @param tagName название тега
     * @param pageable параметры страницы и сортировки
     * @return страница материалов с тегом
     */
    Page<ArticleDTO> getArticlesByTag(Integer languageId, String tagName, Pageable pageable);

    /**
     * Находит опубликованный материал по его адресу.
     *
     * @param slug адресный идентификатор материала
     * @return найденный опубликованный материал
     */
    ArticleDTO getArticleBySlug(String slug);

    /**
     * Находит опубликованный материал по языку и адресу.
     *
     * @param languageId идентификатор языка
     * @param slug адресный идентификатор материала
     * @return найденный опубликованный материал
     */
    ArticleDTO getArticleByLanguageAndSlug(Integer languageId, String slug);

    /**
     * Создаёт материал городского словаря.
     *
     * @param dto данные нового материала
     * @return созданный материал
     */
    ArticleDTO createArticle(ArticleDTO dto);

    /**
     * Обновляет существующий материал.
     *
     * @param id идентификатор материала
     * @param dto новые данные материала
     * @return обновлённый материал
     */
    ArticleDTO updateArticle(Integer id, ArticleDTO dto);

    /**
     * Удаляет материал по идентификатору.
     *
     * @param id идентификатор материала
     */
    void deleteArticle(Integer id);

    /**
     * Меняет статус материала.
     *
     * @param id идентификатор материала
     * @param status новый статус материала
     * @return материал с обновлённым статусом
     */
    ArticleDTO updateStatus(Integer id, String status);
}
