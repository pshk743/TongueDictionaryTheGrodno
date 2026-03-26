package com.autopay.tonguedictionarythegrodno.config;

import com.autopay.tonguedictionarythegrodno.entity.*;
import com.autopay.tonguedictionarythegrodno.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final LanguageRepository languageRepository;
    private final MediaTypeRepository mediaTypeRepository;
    private final CategoryRepository categoryRepository;
    private final SectionTypeRepository sectionTypeRepository;

    @Override
    public void run(String... args) throws Exception {
        // Initialize languages if not exist
        if (languageRepository.count() == 0) {
            languageRepository.saveAll(Arrays.asList(
                    new Language(null, "ru", "Русский", null, null),
                    new Language(null, "be", "Беларуская", null, null),
                    new Language(null, "en", "English", null, null),
                    new Language(null, "zh", "中文", null, null)
            ));
        }

        // Initialize media types if not exist
        if (mediaTypeRepository.count() == 0) {
            Language ru = languageRepository.findByCode("ru").orElse(null);
            mediaTypeRepository.saveAll(Arrays.asList(
                    new MediaType(null, "image", "Изображение", null, null),
                    new MediaType(null, "youtube", "YouTube видео", null, null),
                    new MediaType(null, "video", "Видео файл", null, null),
                    new MediaType(null, "audio", "Аудио", null, null),
                    new MediaType(null, "document", "Документ", null, null),
                    new MediaType(null, "link", "Внешняя ссылка", null, null)
            ));
        }

        // Initialize section types if not exist
        if (sectionTypeRepository.count() == 0) {
            Language ru = languageRepository.findByCode("ru").orElse(null);
            if (ru != null) {
                sectionTypeRepository.saveAll(Arrays.asList(
                        new SectionType(null, "economic_profile", ru, "Экономический профиль", null, null),
                        new SectionType(null, "history", ru, "История", null, null),
                        new SectionType(null, "ecological_profile", ru, "Экологический профиль", null, null),
                        new SectionType(null, "export_profile", ru, "Экспортный профиль", null, null),
                        new SectionType(null, "social_programs", ru, "Социальные программы", null, null),
                        new SectionType(null, "cultural_heritage", ru, "Культурное наследие", null, null),
                        new SectionType(null, "definition", ru, "Дефиниция", null, null),
                        new SectionType(null, "space", ru, "Пространство", null, null),
                        new SectionType(null, "equipment", ru, "Оборудование", null, null),
                        new SectionType(null, "scenarios", ru, "Сценарии", null, null),
                        new SectionType(null, "price_segment", ru, "Ценовой сегмент", null, null),
                        new SectionType(null, "staff", ru, "Персонал", null, null),
                        new SectionType(null, "processes", ru, "Процессы", null, null),
                        new SectionType(null, "variable_attributes", ru, "Вариативные атрибуты", null, null)
                ));
            }
        }

        // Initialize categories if not exist
        if (categoryRepository.count() == 0) {
            Language ru = languageRepository.findByCode("ru").orElse(null);
            if (ru != null) {
                categoryRepository.saveAll(Arrays.asList(
                        new Category(null, null, ru, "Промышленность", "promyshlennost", "Промышленные предприятия Гродно", null, null, null),
                        new Category(null, null, ru, "Строительство", "stroitelstvo", "", null, null, null),
                        new Category(null, null, ru, "Сфера услуг", "sfera_uslug", "Услуги населению", null, null, null)
                ));
            }
        }
    }
}
