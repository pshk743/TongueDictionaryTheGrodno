package regionaltourism.culture.service;

/** Перевод текста и сведения о языках словаря. */
public interface TranslationService {

    /**
     * Переводит текст на другой язык; при ошибке возвращает исходный текст.
     *
     * @param text исходный текст
     * @param fromLang код исходного языка
     * @param toLang код целевого языка
     * @return переведённый или исходный текст
     */
    String translate(String text, String fromLang, String toLang);

    /**
     * Возвращает код языка по его идентификатору.
     *
     * @param languageId идентификатор языка
     * @return код языка
     */
    String getLanguageCode(Integer languageId);

    /**
     * Возвращает отображаемое название языка.
     *
     * @param languageId идентификатор языка
     * @return название языка
     */
    String getLanguageName(Integer languageId);
}
