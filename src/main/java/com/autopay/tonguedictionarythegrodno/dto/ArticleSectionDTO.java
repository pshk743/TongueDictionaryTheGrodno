package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleSectionDTO {
    private Integer id;
    private Integer sectionTypeId;
    private String sectionTypeName;
    private Integer orderNum;
    private String title;
    private String content;
}
