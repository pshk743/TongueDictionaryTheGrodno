package regionaltourism.culture.mapper;

import org.springframework.stereotype.Component;
import regionaltourism.culture.api.dto.*;
import regionaltourism.culture.entity.*;

import java.util.stream.Collectors;

@Component
public class ArticleMapper {
    public ArticleDTO toDto(Article article) {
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
