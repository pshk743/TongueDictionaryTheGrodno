package com.autopay.tonguedictionarythegrodno.service;

import com.autopay.tonguedictionarythegrodno.dto.*;
import com.autopay.tonguedictionarythegrodno.entity.*;
import com.autopay.tonguedictionarythegrodno.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public ArticleDTO getArticleBySlug(String slug) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        return convertToDTO(article);
    }

    public ArticleDTO getArticleByLanguageAndSlug(Integer languageId, String slug) {
        Article article = articleRepository.findByLanguageAndSlug(languageId, slug)
                .orElseThrow(() -> new RuntimeException("Article not found"));
        return convertToDTO(article);
    }

    public ArticleDTO createArticle(ArticleDTO dto) {
        System.out.println("=== Creating article ===");
        System.out.println("Language ID: " + dto.getLanguageId());
        System.out.println("Title: " + dto.getTitle());
        System.out.println("Slug: " + dto.getSlug());
        
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new RuntimeException("Language not found"));

        Article article = new Article();
        article.setLanguage(language);
        article.setSlug(dto.getSlug());
        article.setTitle(dto.getTitle());
        article.setStatus(dto.getStatus() != null ? dto.getStatus() : "draft");

        // Save article first
        Article saved = articleRepository.save(article);
        System.out.println("Article saved with ID: " + saved.getId());

        // Add sections
        if (dto.getSections() != null && !dto.getSections().isEmpty()) {
            saved.setSections(dto.getSections().stream().map(sectionDTO -> {
                ArticleSection section = new ArticleSection();
                section.setArticle(saved);
                section.setTitle(sectionDTO.getTitle());
                section.setContent(sectionDTO.getContent());
                section.setOrderNum(sectionDTO.getOrderNum());
                section.setSectionType(new SectionType());
                section.getSectionType().setId(sectionDTO.getSectionTypeId());
                return section;
            }).collect(Collectors.toList()));
        }

        // Add contacts
        if (dto.getContacts() != null && !dto.getContacts().isEmpty()) {
            saved.setContacts(dto.getContacts().stream().map(contactDTO -> {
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
            saved.setMedia(dto.getMedia().stream().map(mediaDTO -> {
                Media media = new Media();
                media.setArticle(saved);
                media.setDescription(mediaDTO.getDescription());
                media.setUrl(mediaDTO.getUrl());
                MediaType mediaType = mediaTypeRepository.findByCode(mediaDTO.getMediaType())
                        .orElseThrow(() -> new RuntimeException("Media type not found"));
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
                Tag tag = tagRepository.findByName(tagDTO.getName())
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagDTO.getName());
                            return tagRepository.save(newTag);
                        });
                return tag;
            }).collect(Collectors.toList()));
        }

        articleRepository.save(saved);
        System.out.println("Article fully saved");
        
        // Create translations for other languages asynchronously
        new Thread(() -> {
            try {
                Thread.sleep(500); // Small delay to ensure article is committed
                System.out.println("Starting translation creation for article ID: " + saved.getId());
                createTranslations(saved);
            } catch (Exception e) {
                System.err.println("Error in translation thread: " + e.getMessage());
                e.printStackTrace();
            }
        }).start();

        return convertToDTO(articleRepository.findById(saved.getId()).orElse(saved));
    }

    public ArticleDTO updateArticle(Integer id, ArticleDTO dto) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found"));

        article.setTitle(dto.getTitle());
        article.setSlug(dto.getSlug());
        article.setStatus(dto.getStatus());

        // Update sections
        if (dto.getSections() != null) {
            article.getSections().clear();
            article.setSections(dto.getSections().stream().map(sectionDTO -> {
                ArticleSection section = new ArticleSection();
                section.setArticle(article);
                section.setTitle(sectionDTO.getTitle());
                section.setContent(sectionDTO.getContent());
                section.setOrderNum(sectionDTO.getOrderNum());
                section.setSectionType(new SectionType());
                section.getSectionType().setId(sectionDTO.getSectionTypeId());
                return section;
            }).collect(Collectors.toList()));
        }

        // Update contacts
        if (dto.getContacts() != null) {
            article.getContacts().clear();
            article.setContacts(dto.getContacts().stream().map(contactDTO -> {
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
            article.getMedia().clear();
            article.setMedia(dto.getMedia().stream().map(mediaDTO -> {
                Media media = new Media();
                media.setArticle(article);
                media.setDescription(mediaDTO.getDescription());
                media.setUrl(mediaDTO.getUrl());
                MediaType mediaType = mediaTypeRepository.findByCode(mediaDTO.getMediaType())
                        .orElseThrow(() -> new RuntimeException("Media type not found"));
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
            article.setTags(dto.getTags().stream().map(tagDTO -> {
                Tag tag = tagRepository.findByName(tagDTO.getName())
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagDTO.getName());
                            return tagRepository.save(newTag);
                        });
                return tag;
            }).collect(Collectors.toList()));
        }

        Article updated = articleRepository.save(article);
        return convertToDTO(updated);
    }

    public void deleteArticle(Integer id) {
        articleRepository.deleteById(id);
    }

    private void createTranslations(Article originalArticle) {
        // Create translations for other languages (2=Belarusian, 3=English, 4=Chinese)
        Integer[] targetLanguageIds = {2, 3, 4};
        String sourceLanguage = "ru";
        
        for (Integer targetLangId : targetLanguageIds) {
            try {
                Language targetLanguage = languageRepository.findById(targetLangId)
                        .orElse(null);
                
                if (targetLanguage == null) {
                    System.out.println("Language not found for ID: " + targetLangId);
                    continue;
                }

                String targetLangCode = translationService.getLanguageCode(targetLangId);
                System.out.println("Creating translation for language: " + targetLangCode);

                Article translatedArticle = new Article();
                translatedArticle.setLanguage(targetLanguage);
                translatedArticle.setSlug(originalArticle.getSlug());
                
                String translatedTitle = translationService.translate(originalArticle.getTitle(), sourceLanguage, targetLangCode);
                System.out.println("Original title: " + originalArticle.getTitle() + " -> Translated: " + translatedTitle);
                translatedArticle.setTitle(translatedTitle);
                translatedArticle.setStatus(originalArticle.getStatus());

                // Save article first
                Article savedTranslation = articleRepository.save(translatedArticle);
                System.out.println("Article saved with ID: " + savedTranslation.getId());

                // Translate and save sections
                if (originalArticle.getSections() != null && !originalArticle.getSections().isEmpty()) {
                    java.util.List<ArticleSection> translatedSections = new java.util.ArrayList<>();
                    for (ArticleSection section : originalArticle.getSections()) {
                        ArticleSection translatedSection = new ArticleSection();
                        translatedSection.setArticle(savedTranslation);
                        translatedSection.setTitle(translationService.translate(section.getTitle(), sourceLanguage, targetLangCode));
                        translatedSection.setContent(translationService.translate(section.getContent(), sourceLanguage, targetLangCode));
                        translatedSection.setOrderNum(section.getOrderNum());
                        translatedSection.setSectionType(section.getSectionType());
                        translatedSections.add(translatedSection);
                    }
                    savedTranslation.setSections(translatedSections);
                }

                // Copy contacts
                if (originalArticle.getContacts() != null && !originalArticle.getContacts().isEmpty()) {
                    java.util.List<Contact> translatedContacts = new java.util.ArrayList<>();
                    for (Contact contact : originalArticle.getContacts()) {
                        Contact translatedContact = new Contact();
                        translatedContact.setArticle(savedTranslation);
                        translatedContact.setType(contact.getType());
                        translatedContact.setValue(contact.getValue());
                        translatedContact.setOrderNum(contact.getOrderNum());
                        translatedContacts.add(translatedContact);
                    }
                    savedTranslation.setContacts(translatedContacts);
                }

                // Copy and translate media
                if (originalArticle.getMedia() != null && !originalArticle.getMedia().isEmpty()) {
                    java.util.List<Media> translatedMedia = new java.util.ArrayList<>();
                    for (Media media : originalArticle.getMedia()) {
                        Media translatedMediaItem = new Media();
                        translatedMediaItem.setArticle(savedTranslation);
                        translatedMediaItem.setMediaType(media.getMediaType());
                        translatedMediaItem.setDescription(translationService.translate(media.getDescription(), sourceLanguage, targetLangCode));
                        translatedMediaItem.setUrl(media.getUrl());
                        translatedMedia.add(translatedMediaItem);
                    }
                    savedTranslation.setMedia(translatedMedia);
                }

                // Copy categories
                if (originalArticle.getCategories() != null && !originalArticle.getCategories().isEmpty()) {
                    savedTranslation.setCategories(originalArticle.getCategories());
                }

                // Copy tags
                if (originalArticle.getTags() != null && !originalArticle.getTags().isEmpty()) {
                    savedTranslation.setTags(originalArticle.getTags());
                }

                // Save everything
                articleRepository.save(savedTranslation);
                System.out.println("Translation created successfully for language: " + targetLangCode);
            } catch (Exception e) {
                System.err.println("Error creating translation for language " + targetLangId + ": " + e.getMessage());
                e.printStackTrace();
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
                    .map(media -> new MediaDTO(media.getId(), media.getMediaType().getCode(), media.getDescription(), media.getUrl()))
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    private ArticleSectionDTO convertSectionToDTO(ArticleSection section) {
        ArticleSectionDTO dto = new ArticleSectionDTO();
        dto.setId(section.getId());
        dto.setSectionTypeId(section.getSectionType().getId());
        dto.setSectionTypeName(section.getSectionType().getName());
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
