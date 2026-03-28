package com.autopay.tonguedictionarythegrodno.service;

import com.autopay.tonguedictionarythegrodno.dto.*;
import com.autopay.tonguedictionarythegrodno.entity.*;
import com.autopay.tonguedictionarythegrodno.repository.*;
import com.autopay.tonguedictionarythegrodno.util.SlugUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final LanguageRepository languageRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final MediaTypeRepository mediaTypeRepository;
    private final SectionTypeRepository sectionTypeRepository;
    private final TranslationService translationService;

    public Page<ArticleDTO> getAllArticles(Pageable pageable) {
        return articleRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    public Page<ArticleDTO> getPublishedArticles(Integer languageId, Pageable pageable) {
        return articleRepository.findByLanguageIdAndStatus(languageId, "published", pageable)
                .map(this::convertToDTO);
    }

    public ArticleDTO getArticleById(Integer id) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        return convertToDTO(article);
    }

    public Page<ArticleDTO> searchArticles(Integer languageId, String query, Pageable pageable) {
        return articleRepository.searchByLanguageAndQuery(languageId, query, pageable)
                .map(this::convertToDTO);
    }

    public Page<ArticleDTO> getArticlesByCategory(Integer languageId, Integer categoryId, Pageable pageable) {
        return articleRepository.findByLanguageAndCategory(languageId, categoryId, pageable)
                .map(this::convertToDTO);
    }

    public Page<ArticleDTO> getArticlesByTag(Integer languageId, String tagName, Pageable pageable) {
        return articleRepository.findByLanguageAndTagName(languageId, tagName, pageable)
                .map(this::convertToDTO);
    }

    public ArticleDTO getArticleBySlug(String slug) {
        Article article = articleRepository.findFirstBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Article not found: " + slug));
        return convertToDTO(article);
    }

    public ArticleDTO getArticleByLanguageAndSlug(Integer languageId, String slug) {
        Article article = articleRepository.findByLanguageAndSlug(languageId, slug)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        return convertToDTO(article);
    }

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

        // Создаём переводы асинхронно
        new Thread(() -> {
            try {
                Thread.sleep(500);
                createTranslations(saved);
            } catch (Exception e) {
                System.err.println("Error in translation thread: " + e.getMessage());
            }
        }).start();

        return convertToDTO(articleRepository.findById(saved.getId()).orElse(saved));
    }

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
        return convertToDTO(updated);
    }

    public void deleteArticle(Integer id) {
        articleRepository.deleteById(id);
    }

    public ArticleDTO updateStatus(Integer id, String status) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found: " + id));
        article.setStatus(status);
        articleRepository.save(article);
        return convertToDTO(article);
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
                System.err.println("Translation error for lang " + targetLangId + ": " + e.getMessage());
            }
        }
    }
    private ArticleDTO convertToDTO(Article article) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setSlug(article.getSlug());
        dto.setTitle(article.getTitle());
        dto.setStatus(article.getStatus());
        dto.setLanguageId(article.getLanguage().getId());
        dto.setCreatedAt(article.getCreatedAt());
        dto.setUpdatedAt(article.getUpdatedAt());

        if (article.getSections() != null) {
            dto.setSections(article.getSections().stream()
                    .map(this::convertSectionToDTO)
                    .collect(Collectors.toList()));
        }

        if (article.getTags() != null) {
            dto.setTags(article.getTags().stream()
                    .map(tag -> new TagDTO(tag.getId(), tag.getName()))
                    .collect(Collectors.toList()));
        }

        if (article.getCategories() != null) {
            dto.setCategories(article.getCategories().stream()
                    .map(this::convertCategoryToDTO)
                    .collect(Collectors.toList()));
        }

        if (article.getContacts() != null) {
            dto.setContacts(article.getContacts().stream()
                    .map(contact -> new ContactDTO(contact.getId(), contact.getType(), contact.getValue(), contact.getOrderNum()))
                    .collect(Collectors.toList()));
        }

        if (article.getMedia() != null) {
            dto.setMedia(article.getMedia().stream()
                    .map(media -> new MediaDTO(
                            media.getId(),
                            media.getMediaType().getCode(),
                            media.getLanguage() != null ? media.getLanguage().getId() : null,
                            media.getDescription(),
                            media.getUrl()))
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private ArticleSectionDTO convertSectionToDTO(ArticleSection section) {
        ArticleSectionDTO dto = new ArticleSectionDTO();
        dto.setId(section.getId());
        if (section.getSectionType() != null) {
            dto.setSectionTypeId(section.getSectionType().getId());
            dto.setSectionTypeName(section.getSectionType().getName());
        }
        dto.setOrderNum(section.getOrderNum());
        dto.setTitle(section.getTitle());
        dto.setContent(section.getContent());
        return dto;
    }

    private CategoryDTO convertCategoryToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setId(category.getId());
        dto.setLanguageId(category.getLanguage().getId());
        dto.setName(category.getName());
        dto.setCode(category.getCode());
        dto.setDescription(category.getDescription());
        if (category.getChildren() != null) {
            dto.setChildren(category.getChildren().stream()
                    .map(this::convertCategoryToDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }
}
