package com.autopay.tonguedictionarythegrodno.util;

import java.text.Normalizer;
import java.util.Map;

public class SlugUtils {

    // Таблица транслитерации кириллица → латиница
    private static final Map<Character, String> TRANSLIT = Map.ofEntries(
            Map.entry('а', "a"), Map.entry('б', "b"), Map.entry('в', "v"),
            Map.entry('г', "g"), Map.entry('д', "d"), Map.entry('е', "e"),
            Map.entry('ё', "yo"), Map.entry('ж', "zh"), Map.entry('з', "z"),
            Map.entry('и', "i"), Map.entry('й', "j"), Map.entry('к', "k"),
            Map.entry('л', "l"), Map.entry('м', "m"), Map.entry('н', "n"),
            Map.entry('о', "o"), Map.entry('п', "p"), Map.entry('р', "r"),
            Map.entry('с', "s"), Map.entry('т', "t"), Map.entry('у', "u"),
            Map.entry('ф', "f"), Map.entry('х', "kh"), Map.entry('ц', "ts"),
            Map.entry('ч', "ch"), Map.entry('ш', "sh"), Map.entry('щ', "sch"),
            Map.entry('ъ', ""), Map.entry('ы', "y"), Map.entry('ь', ""),
            Map.entry('э', "e"), Map.entry('ю', "yu"), Map.entry('я', "ya"),
            // Белорусские
            Map.entry('ў', "u"), Map.entry('і', "i"), Map.entry('ґ', "g")
    );

    /**
     * Генерирует slug из заголовка.
     * Пример: "Завод Азот" → "zavod-azot"
     */
    public static String generate(String title) {
        if (title == null || title.isBlank()) return "article";

        String lower = title.toLowerCase();
        StringBuilder sb = new StringBuilder();

        for (char c : lower.toCharArray()) {
            if (TRANSLIT.containsKey(c)) {
                sb.append(TRANSLIT.get(c));
            } else if (Character.isLetterOrDigit(c)) {
                // Нормализуем латинские символы с диакритикой
                String normalized = Normalizer.normalize(String.valueOf(c), Normalizer.Form.NFD)
                        .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
                sb.append(normalized);
            } else if (c == ' ' || c == '-' || c == '_') {
                sb.append('-');
            }
            // Остальные символы пропускаем
        }

        // Убираем двойные дефисы и крайние дефисы
        String slug = sb.toString()
                .replaceAll("-{2,}", "-")
                .replaceAll("^-|-$", "");

        return slug.isEmpty() ? "article" : slug;
    }

    /**
     * Делает slug уникальным, добавляя суффикс если нужно.
     * Пример: "zavod-azot" → "zavod-azot-2"
     */
    public static String makeUnique(String base, java.util.function.Predicate<String> exists) {
        if (!exists.test(base)) return base;
        int counter = 2;
        while (exists.test(base + "-" + counter)) {
            counter++;
        }
        return base + "-" + counter;
    }
}
