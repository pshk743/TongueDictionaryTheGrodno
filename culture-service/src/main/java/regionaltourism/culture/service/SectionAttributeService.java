package regionaltourism.culture.service;

import regionaltourism.culture.api.dto.SectionAttributeDTO;

import java.util.List;

/** Операции с атрибутами разделов материалов. */
public interface SectionAttributeService {

    /**
     * Возвращает атрибуты типа раздела.
     *
     * @param sectionTypeId идентификатор типа раздела
     * @return список атрибутов
     */
    List<SectionAttributeDTO> getAttributesBySectionType(Integer sectionTypeId);

    /**
     * Возвращает атрибуты типа раздела на выбранном языке.
     *
     * @param sectionTypeId идентификатор типа раздела
     * @param languageId идентификатор языка
     * @return список атрибутов на выбранном языке
     */
    List<SectionAttributeDTO> getAttributesBySectionTypeAndLanguage(Integer sectionTypeId, Integer languageId);

    /**
     * Создаёт атрибут раздела.
     *
     * @param dto данные нового атрибута
     * @return созданный атрибут
     */
    SectionAttributeDTO createAttribute(SectionAttributeDTO dto);

    /**
     * Обновляет атрибут раздела.
     *
     * @param id идентификатор атрибута
     * @param dto новые данные атрибута
     * @return обновлённый атрибут
     */
    SectionAttributeDTO updateAttribute(Integer id, SectionAttributeDTO dto);

    /**
     * Удаляет атрибут по идентификатору.
     *
     * @param id идентификатор атрибута
     */
    void deleteAttribute(Integer id);

    /**
     * Удаляет все атрибуты типа раздела.
     *
     * @param sectionTypeId идентификатор типа раздела
     */
    void deleteAttributesBySectionType(Integer sectionTypeId);
}
