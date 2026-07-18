package regionaltourism.culture.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import regionaltourism.culture.entity.Article;
import regionaltourism.culture.entity.Language;
import regionaltourism.culture.mapper.ArticleMapper;
import regionaltourism.culture.repository.ArticleRepository;
import regionaltourism.culture.repository.CategoryRepository;
import regionaltourism.culture.repository.LanguageRepository;
import regionaltourism.culture.repository.MediaTypeRepository;
import regionaltourism.culture.repository.SectionTypeRepository;
import regionaltourism.culture.repository.TagRepository;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArticleServiceImplTest {
    private final ArticleRepository articles = mock(ArticleRepository.class);
    private final ArticleServiceImpl service = new ArticleServiceImpl(articles,
            mock(LanguageRepository.class), mock(CategoryRepository.class),
            mock(TagRepository.class), mock(MediaTypeRepository.class),
            mock(SectionTypeRepository.class), mock(ApplicationEventPublisher.class), new ArticleMapper());

    @Test
    void publicSlugDoesNotReturnDraft() {
        when(articles.findFirstBySlugAndStatus("history", "published")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getArticleBySlug("history"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void returnsPublishedArticleInRequestedLanguage() {
        Language language = new Language();
        language.setId(1);
        Article article = new Article();
        article.setId(10);
        article.setLanguage(language);
        article.setSlug("history");
        article.setTitle("История Гродно");
        article.setStatus("published");
        when(articles.findByLanguageIdAndSlugAndStatus(1, "history", "published"))
                .thenReturn(Optional.of(article));

        var result = service.getArticleByLanguageAndSlug(1, "history");

        assertEquals(10, result.getId());
        assertEquals("История Гродно", result.getTitle());
    }
}
