package regionaltourism.culture.service;

import regionaltourism.culture.api.dto.SectionTypeDTO;

import java.util.List;

/** Операции с типами разделов материалов. */
public interface SectionTypeService {

    /**
     * Возвращает все типы разделов.
     *
     * @return список типов разделов
     */
    List<SectionTypeDTO> getAllSectionTypes();

    /**
     * Возвращает типы разделов на выбранном языке.
     *
     * @param languageId идентификатор языка
     * @return список типов разделов
     */
    List<SectionTypeDTO> getSectionTypesByLanguage(Integer languageId);

    /**
     * Находит тип раздела по идентификатору.
     *
     * @param id идентификатор типа раздела
     * @return найденный тип раздела
     */
    SectionTypeDTO getSectionTypeById(Integer id);

    /**
     * Создаёт тип раздела.
     *
     * @param dto данные нового типа раздела
     * @return созданный тип раздела
     */
    SectionTypeDTO createSectionType(SectionTypeDTO dto);

    /**
     * Обновляет тип раздела.
     *
     * @param id идентификатор типа раздела
     * @param dto новые данные типа раздела
     * @return обновлённый тип раздела
     */
    SectionTypeDTO updateSectionType(Integer id, SectionTypeDTO dto);

    /**
     * Удаляет тип раздела по идентификатору.
     *
     * @param id идентификатор типа раздела
     */
    void deleteSectionType(Integer id);
}
