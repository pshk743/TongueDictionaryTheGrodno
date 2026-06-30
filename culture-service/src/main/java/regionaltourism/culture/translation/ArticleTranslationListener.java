package regionaltourism.culture.translation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import regionaltourism.culture.entity.*;
import regionaltourism.culture.repository.ArticleRepository;
import regionaltourism.culture.repository.LanguageRepository;
import regionaltourism.culture.service.TranslationService;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ArticleTranslationListener {
    private final ArticleRepository articleRepository;
    private final LanguageRepository languageRepository;
    private final TranslationService translationService;

    @Async("cultureTranslationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onArticleCreated(ArticleCreatedEvent event) {
        createTranslations(event.article());
    }

    private void createTranslations(Article originalArticle) {
        Integer[] targetLanguageIds = {2, 3, 4};
        String sourceLang = "ru";

        for (Integer targetLangId : targetLanguageIds) {
            try {
                Language targetLanguage = languageRepository.findById(targetLangId).orElse(null);
                if (targetLanguage == null) continue;

                String targetLangCode = translationService.getLanguageCode(targetLangId);

                // Проверяем — перевод уже существует?
                if (articleRepository.findByLanguageAndSlug(targetLangId, originalArticle.getSlug()).isPresent()) {
                    continue;
                }

                Article translation = new Article();
                translation.setLanguage(targetLanguage);
                translation.setSlug(originalArticle.getSlug());
                translation.setTitle(translationService.translate(originalArticle.getTitle(), sourceLang, targetLangCode));
                translation.setStatus(originalArticle.getStatus());

                Article saved = articleRepository.save(translation);

                // Секции
                if (originalArticle.getSections() != null && !originalArticle.getSections().isEmpty()) {
                    List<ArticleSection> sections = new ArrayList<>();
                    for (ArticleSection s : originalArticle.getSections()) {
                        ArticleSection ts = new ArticleSection();
                        ts.setArticle(saved);
                        ts.setTitle(s.getTitle() != null ? translationService.translate(s.getTitle(), sourceLang, targetLangCode) : null);
                        ts.setContent(s.getContent() != null ? translationService.translate(s.getContent(), sourceLang, targetLangCode) : null);
                        ts.setOrderNum(s.getOrderNum());
                        ts.setSectionType(s.getSectionType());
                        sections.add(ts);
                    }
                    saved.setSections(sections);
                }

                // Контакты
                if (originalArticle.getContacts() != null && !originalArticle.getContacts().isEmpty()) {
                    List<Contact> contacts = new ArrayList<>();
                    for (Contact c : originalArticle.getContacts()) {
                        Contact tc = new Contact();
                        tc.setArticle(saved);
                        tc.setType(c.getType());
                        tc.setValue(c.getValue());
                        tc.setOrderNum(c.getOrderNum());
                        contacts.add(tc);
                    }
                    saved.setContacts(contacts);
                }

                // Медиа
                if (originalArticle.getMedia() != null && !originalArticle.getMedia().isEmpty()) {
                    List<Media> mediaList = new ArrayList<>();
                    for (Media m : originalArticle.getMedia()) {
                        Media tm = new Media();
                        tm.setArticle(saved);
                        tm.setMediaType(m.getMediaType());
                        tm.setLanguage(targetLanguage);
                        tm.setDescription(m.getDescription() != null ? translationService.translate(m.getDescription(), sourceLang, targetLangCode) : null);
                        tm.setUrl(m.getUrl());
                        mediaList.add(tm);
                    }
                    saved.setMedia(mediaList);
                }

                // Категории и теги — копируем как есть
                if (originalArticle.getCategories() != null) saved.setCategories(originalArticle.getCategories());
                if (originalArticle.getTags() != null) saved.setTags(originalArticle.getTags());

                articleRepository.save(saved);

            } catch (Exception e) {
                log.warn("Translation failed for language {}", targetLangId, e);
            }
        }
    }
}
