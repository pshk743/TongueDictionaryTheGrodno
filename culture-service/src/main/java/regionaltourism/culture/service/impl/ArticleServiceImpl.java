package regionaltourism.culture.service.impl;

import regionaltourism.culture.service.ArticleService;

import regionaltourism.culture.api.dto.*;
import regionaltourism.culture.entity.*;
import regionaltourism.culture.repository.*;
import regionaltourism.culture.util.SlugUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import regionaltourism.culture.translation.ArticleCreatedEvent;
import regionaltourism.culture.mapper.ArticleMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleServiceImpl implements ArticleService {
    private final ArticleRepository articleRepository;
    private final LanguageRepository languageRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final MediaTypeRepository mediaTypeRepository;
    private final SectionTypeRepository sectionTypeRepository;
    private final ApplicationEventPublisher events;
    private final ArticleMapper articleMapper;

    @Override
    public Page<ArticleDTO> getAllArticles(Pageable pageable) {
        return articleRepository.findAll(pageable)
                .map(articleMapper::toDto);
    }

    @Override
    public Page<ArticleDTO> getPublishedArticles(Integer languageId, Pageable pageable) {
        return articleRepository.findByLanguageIdAndStatus(languageId, "published", pageable)
                .map(articleMapper::toDto);
    }

    @Override
    public ArticleDTO getArticleById(Integer id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        return articleMapper.toDto(article);
    }

    @Override
    public Page<ArticleDTO> searchArticles(Integer languageId, String query, Pageable pageable) {
        return articleRepository.searchByLanguageAndQuery(languageId, query, pageable)
                .map(articleMapper::toDto);
    }

    @Override
    public Page<ArticleDTO> getArticlesByCategory(Integer languageId, Integer categoryId, Pageable pageable) {
        return articleRepository.findByLanguageAndCategory(languageId, categoryId, pageable)
                .map(articleMapper::toDto);
    }

    @Override
    public Page<ArticleDTO> getArticlesByTag(Integer languageId, String tagName, Pageable pageable) {
        return articleRepository.findByLanguageAndTagName(languageId, tagName, pageable)
                .map(articleMapper::toDto);
    }

    @Override
    public ArticleDTO getArticleBySlug(String slug) {
        Article article = articleRepository.findFirstBySlugAndStatus(slug, "published")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));
        return articleMapper.toDto(article);
    }

    @Override
    public ArticleDTO getArticleByLanguageAndSlug(Integer languageId, String slug) {
        Article article = articleRepository.findByLanguageIdAndSlugAndStatus(languageId, slug, "published")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));
        return articleMapper.toDto(article);
    }

    @Override
    public ArticleDTO createArticle(ArticleDTO dto) {
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new RuntimeException("Language not found: " + dto.getLanguageId()));

        // Автогенерация slug из title
        String baseSlug = SlugUtils.generate(dto.getTitle());
        final Integer langId = language.getId();
        String slug = SlugUtils.makeUnique(baseSlug,
                candidate -> articleRepository.findByLanguageAndSlug(langId, candidate).isPresent());

        Article article = new Article();
        article.setLanguage(language);
        article.setSlug(slug);
        article.setTitle(dto.getTitle());
        article.setStatus(dto.getStatus() != null ? dto.getStatus() : "draft");

        Article saved = articleRepository.save(article);

        // Add sections
        if (dto.getSections() != null && !dto.getSections().isEmpty()) {
            saved.setSections(dto.getSections().stream()
                    .map(sectionDTO -> {
                ArticleSection section = new ArticleSection();
                section.setArticle(saved);
                section.setTitle(sectionDTO.getTitle());
                section.setContent(sectionDTO.getContent());
                section.setOrderNum(sectionDTO.getOrderNum() != null ? sectionDTO.getOrderNum() : 0);
                if (sectionDTO.getSectionTypeId() != null) {
                    SectionType sectionType = sectionTypeRepository.findById(sectionDTO.getSectionTypeId())
                            .orElseThrow(() -> new RuntimeException("SectionType not found: " + sectionDTO.getSectionTypeId()));
                    section.setSectionType(sectionType);
                }
                return section;
            }).collect(Collectors.toList()));
        }

        // Add contacts
        if (dto.getContacts() != null && !dto.getContacts().isEmpty()) {
            saved.setContacts(dto.getContacts().stream()
                    .filter(contactDTO -> contactDTO.getValue() != null && !contactDTO.getValue().isBlank())
                    .map(contactDTO -> {
                        Contact contact = new Contact();
                        contact.setArticle(saved);
                        contact.setType(contactDTO.getType());
                        contact.setValue(contactDTO.getValue());
                        contact.setOrderNum(contactDTO.getOrderNum());
                        return contact;
                    }).collect(Collectors.toList()));
        }

        // Add media
        if (dto.getMedia() != null && !dto.getMedia().isEmpty()) {
            saved.setMedia(dto.getMedia().stream()
                    .filter(mediaDTO -> mediaDTO.getUrl() != null && !mediaDTO.getUrl().isBlank())
                    .map(mediaDTO -> {
                        Media media = new Media();
                        media.setArticle(saved);
                        media.setLanguage(language);
                        media.setDescription(mediaDTO.getDescription());
                        media.setUrl(mediaDTO.getUrl());
                        MediaType mediaType = mediaTypeRepository.findByCode(mediaDTO.getMediaType())
                                .orElseThrow(() -> new RuntimeException("Media type not found: " + mediaDTO.getMediaType()));
                        media.setMediaType(mediaType);
                        return media;
                    }).collect(Collectors.toList()));
        }

        // Add categories
        if (dto.getCategories() != null && !dto.getCategories().isEmpty()) {
            saved.setCategories(dto.getCategories().stream()
                    .map(cat -> categoryRepository.findById(cat.getId())
                            .orElseThrow(() -> new RuntimeException("Category not found")))
                    .collect(Collectors.toList()));
        }

        // Add tags
        if (dto.getTags() != null && !dto.getTags().isEmpty()) {
            saved.setTags(dto.getTags().stream().map(tagDTO -> {
                if (tagDTO.getName() == null || tagDTO.getName().isBlank()) return null;
                return tagRepository.findByNameAndLanguageId(tagDTO.getName(), language.getId())
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagDTO.getName());
                            newTag.setLanguage(language);
                            return tagRepository.save(newTag);
                        });
            }).filter(t -> t != null).collect(Collectors.toList()));
        }

        articleRepository.save(saved);

        events.publishEvent(new ArticleCreatedEvent(saved));

        return articleMapper.toDto(articleRepository.findById(saved.getId()).orElse(saved));
    }

    @Override
    public ArticleDTO updateArticle(Integer id, ArticleDTO dto) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found: " + id));

        // Если title изменился — регенерируем slug
        if (dto.getTitle() != null && !dto.getTitle().equals(article.getTitle())) {
            String baseSlug = SlugUtils.generate(dto.getTitle());
            final Integer langId = article.getLanguage().getId();
            final Integer articleId = article.getId();
            String newSlug = SlugUtils.makeUnique(baseSlug,
                    candidate -> articleRepository.findByLanguageAndSlug(langId, candidate)
                            .map(a -> !a.getId().equals(articleId))
                            .orElse(false));
            article.setSlug(newSlug);
            article.setTitle(dto.getTitle());
        }

        if (dto.getStatus() != null) article.setStatus(dto.getStatus());

        // Update sections
        if (dto.getSections() != null) {
            if (article.getSections() == null) {
                article.setSections(new ArrayList<>());
            } else {
                article.getSections().clear();
            }
            article.getSections().addAll(dto.getSections().stream()
                    .map(sectionDTO -> {
                        ArticleSection section = new ArticleSection();
                        section.setArticle(article);
                        section.setTitle(sectionDTO.getTitle());
                        section.setContent(sectionDTO.getContent());
                        section.setOrderNum(sectionDTO.getOrderNum() != null ? sectionDTO.getOrderNum() : 0);
                        if (sectionDTO.getSectionTypeId() != null) {
                            SectionType sectionType = sectionTypeRepository.findById(sectionDTO.getSectionTypeId())
                                    .orElseThrow(() -> new RuntimeException("SectionType not found: " + sectionDTO.getSectionTypeId()));
                            section.setSectionType(sectionType);
                        }
                        return section;
                    }).collect(Collectors.toList()));
        }

        // Update contacts
        if (dto.getContacts() != null) {
            if (article.getContacts() == null) {
                article.setContacts(new ArrayList<>());
            } else {
                article.getContacts().clear();
            }
            article.getContacts().addAll(dto.getContacts().stream()
                    .filter(contactDTO -> contactDTO.getValue() != null && !contactDTO.getValue().isBlank())
                    .map(contactDTO -> {
                        Contact contact = new Contact();
                        contact.setArticle(article);
                        contact.setType(contactDTO.getType());
                        contact.setValue(contactDTO.getValue());
                        contact.setOrderNum(contactDTO.getOrderNum());
                        return contact;
                    }).collect(Collectors.toList()));
        }

        // Update media
        if (dto.getMedia() != null) {
            if (article.getMedia() == null) {
                article.setMedia(new ArrayList<>());
            } else {
                article.getMedia().clear();
            }
            Language language = article.getLanguage();
            article.getMedia().addAll(dto.getMedia().stream()
                    .filter(mediaDTO -> mediaDTO.getUrl() != null && !mediaDTO.getUrl().isBlank())
                    .map(mediaDTO -> {
                        Media media = new Media();
                        media.setArticle(article);
                        media.setLanguage(language);
                        media.setDescription(mediaDTO.getDescription());
                        media.setUrl(mediaDTO.getUrl());
                        MediaType mediaType = mediaTypeRepository.findByCode(mediaDTO.getMediaType())
                                .orElseThrow(() -> new RuntimeException("Media type not found: " + mediaDTO.getMediaType()));
                        media.setMediaType(mediaType);
                        return media;
                    }).collect(Collectors.toList()));
        }

        // Update categories
        if (dto.getCategories() != null) {
            article.setCategories(dto.getCategories().stream()
                    .map(cat -> categoryRepository.findById(cat.getId())
                            .orElseThrow(() -> new RuntimeException("Category not found")))
                    .collect(Collectors.toList()));
        }

        // Update tags
        if (dto.getTags() != null) {
            Language language = article.getLanguage();
            article.setTags(dto.getTags().stream().map(tagDTO -> {
                if (tagDTO.getName() == null || tagDTO.getName().isBlank()) return null;
                return tagRepository.findByNameAndLanguageId(tagDTO.getName(), language.getId())
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagDTO.getName());
                            newTag.setLanguage(language);
                            return tagRepository.save(newTag);
                        });
            }).filter(t -> t != null).collect(Collectors.toList()));
        }

        Article updated = articleRepository.save(article);
        return articleMapper.toDto(updated);
    }

    @Override
    public void deleteArticle(Integer id) {
        articleRepository.deleteById(id);
    }

    @Override
    public ArticleDTO updateStatus(Integer id, String status) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found: " + id));
        article.setStatus(status);
        articleRepository.save(article);
        return articleMapper.toDto(article);
    }

}
