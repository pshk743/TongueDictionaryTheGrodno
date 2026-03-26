package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDTO {
    private Integer id;
    private String slug;
    private String title;
    private String status;
    private Integer languageId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ArticleSectionDTO> sections;
    private List<TagDTO> tags;
    private List<CategoryDTO> categories;
    private List<ContactDTO> contacts;
    private List<MediaDTO> media;
}
