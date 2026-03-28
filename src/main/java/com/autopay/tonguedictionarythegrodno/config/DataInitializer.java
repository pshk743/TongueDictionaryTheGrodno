package com.autopay.tonguedictionarythegrodno.config;

import com.autopay.tonguedictionarythegrodno.entity.*;
import com.autopay.tonguedictionarythegrodno.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final LanguageRepository languageRepository;
    private final MediaTypeRepository mediaTypeRepository;
    private final CategoryRepository categoryRepository;
    private final SectionTypeRepository sectionTypeRepository;
    private final CategorySectionTypeRepository categorySectionTypeRepository;
    private final JdbcTemplate jdbcTemplate;

    // Коды секций и их названия по языкам
    private static final Map<String, Map<String, String>> SECTION_TYPE_NAMES = Map.ofEntries(
            Map.entry("economic_profile", Map.of(
                    "ru", "Экономический профиль",
                    "be", "Эканамічны профіль",
                    "en", "Economic Profile",
                    "zh", "经济概况")),
            Map.entry("history", Map.of(
                    "ru", "История",
                    "be", "Гісторыя",
                    "en", "History",
                    "zh", "历史")),
            Map.entry("ecological_profile", Map.of(
                    "ru", "Экологический профиль",
                    "be", "Экалагічны профіль",
                    "en", "Ecological Profile",
                    "zh", "生态概况")),
            Map.entry("export_profile", Map.of(
                    "ru", "Экспортный профиль",
                    "be", "Экспартны профіль",
                    "en", "Export Profile",
                    "zh", "出口概况")),
            Map.entry("social_programs", Map.of(
                    "ru", "Социальные программы",
                    "be", "Сацыяльныя праграмы",
                    "en", "Social Programs",
                    "zh", "社会项目")),
            Map.entry("cultural_heritage", Map.of(
                    "ru", "Культурное наследие",
                    "be", "Культурная спадчына",
                    "en", "Cultural Heritage",
                    "zh", "文化遗产")),
            Map.entry("definition", Map.of(
                    "ru", "Дефиниция",
                    "be", "Дэфініцыя",
                    "en", "Definition",
                    "zh", "定义")),
            Map.entry("space", Map.of(
                    "ru", "Пространство",
                    "be", "Прастора",
                    "en", "Space",
                    "zh", "空间")),
            Map.entry("equipment", Map.of(
                    "ru", "Оборудование",
                    "be", "Абсталяванне",
                    "en", "Equipment",
                    "zh", "设备")),
            Map.entry("scenarios", Map.of(
                    "ru", "Сценарии",
                    "be", "Сцэнарыі",
                    "en", "Scenarios",
                    "zh", "场景")),
            Map.entry("price_segment", Map.of(
                    "ru", "Ценовой сегмент",
                    "be", "Цэнавы сегмент",
                    "en", "Price Segment",
                    "zh", "价格段")),
            Map.entry("staff", Map.of(
                    "ru", "Персонал",
                    "be", "Персанал",
                    "en", "Staff",
                    "zh", "员工")),
            Map.entry("processes", Map.of(
                    "ru", "Процессы",
                    "be", "Працэсы",
                    "en", "Processes",
                    "zh", "流程")),
            Map.entry("variable_attributes", Map.of(
                    "ru", "Вариативные атрибуты",
                    "be", "Варыятыўныя атрыбуты",
                    "en", "Variable Attributes",
                    "zh", "可变属性"))
    );

    @Override
    public void run(String... args) throws Exception {
        migrateSchema();
        initLanguages();
        initMediaTypes();
        initSectionTypes();
        initCategories();
    }

    /**
     * Применяем изменения схемы которые Hibernate ddl-auto=update не делает сам
     * (снятие NOT NULL с существующей колонки).
     */
    private void migrateSchema() {
        try {
            jdbcTemplate.execute(
                "ALTER TABLE article_section ALTER COLUMN section_type_id DROP NOT NULL"
            );
        } catch (Exception e) {
            // Колонка уже nullable или таблица ещё не создана — игнорируем
        }
    }

    private void initLanguages() {
        if (languageRepository.count() == 0) {
            languageRepository.saveAll(Arrays.asList(
                    new Language(null, "ru", "Русский", null, null),
                    new Language(null, "be", "Беларуская", null, null),
                    new Language(null, "en", "English", null, null),
                    new Language(null, "zh", "中文", null, null)
            ));
        }
    }

    private void initMediaTypes() {
        if (mediaTypeRepository.count() == 0) {
            mediaTypeRepository.saveAll(Arrays.asList(
                    new MediaType(null, "image", "Изображение", null, null),
                    new MediaType(null, "youtube", "YouTube видео", null, null),
                    new MediaType(null, "video", "Видео файл", null, null),
                    new MediaType(null, "audio", "Аудио", null, null),
                    new MediaType(null, "document", "Документ", null, null),
                    new MediaType(null, "link", "Внешняя ссылка", null, null)
            ));
        }
    }

    private void initSectionTypes() {
        if (sectionTypeRepository.count() == 0) {
            // Создаём типы секций для каждого языка
            String[] langCodes = {"ru", "be", "en", "zh"};
            for (String langCode : langCodes) {
                Language lang = languageRepository.findByCode(langCode).orElse(null);
                if (lang == null) continue;

                for (Map.Entry<String, Map<String, String>> entry : SECTION_TYPE_NAMES.entrySet()) {
                    String code = entry.getKey() + "_" + langCode; // уникальный код per-language
                    String name = entry.getValue().getOrDefault(langCode, entry.getValue().get("ru"));
                    sectionTypeRepository.save(
                            new SectionType(null, code, lang, name, null, null)
                    );
                }
            }
        }
    }

    private void initCategories() {
        if (categoryRepository.count() == 0) {
            Language ru = languageRepository.findByCode("ru").orElse(null);
            if (ru == null) return;

            List<Category> categories = categoryRepository.saveAll(Arrays.asList(
                    new Category(null, null, ru, "Промышленность", "promyshlennost",
                            "Промышленные предприятия Гродно", null, null, null),
                    new Category(null, null, ru, "Строительство", "stroitelstvo",
                            "", null, null, null),
                    new Category(null, null, ru, "Сфера услуг", "sfera_uslug",
                            "Услуги населению", null, null, null)
            ));

            // Привязываем типы секций к категориям
            // Для "Промышленность" — economic_profile, history, ecological_profile, export_profile
            bindSectionTypesToCategory(categories.get(0),
                    new String[]{"economic_profile_ru", "history_ru", "ecological_profile_ru", "export_profile_ru"},
                    new boolean[]{true, false, false, false});

            // Для "Строительство" — definition, space, equipment, processes
            bindSectionTypesToCategory(categories.get(1),
                    new String[]{"definition_ru", "space_ru", "equipment_ru", "processes_ru"},
                    new boolean[]{true, false, false, false});

            // Для "Сфера услуг" — definition, space, staff, price_segment, scenarios
            bindSectionTypesToCategory(categories.get(2),
                    new String[]{"definition_ru", "space_ru", "staff_ru", "price_segment_ru", "scenarios_ru"},
                    new boolean[]{true, false, false, false, false});
        }
    }

    private void bindSectionTypesToCategory(Category category, String[] sectionTypeCodes, boolean[] required) {
        for (int i = 0; i < sectionTypeCodes.length; i++) {
            String code = sectionTypeCodes[i];
            SectionType st = sectionTypeRepository.findByCode(code).orElse(null);
            if (st == null) continue;

            CategorySectionType cst = new CategorySectionType();
            cst.setCategory(category);
            cst.setSectionType(st);
            cst.setOrderNum(i);
            cst.setIsRequired(required[i]);
            categorySectionTypeRepository.save(cst);
        }
    }
}
