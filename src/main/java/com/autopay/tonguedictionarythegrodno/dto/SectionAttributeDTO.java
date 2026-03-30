package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SectionAttributeDTO {
    private Integer id;
    private Integer sectionTypeId;
    private String sectionTypeName;
    private String key;
    private Integer languageId;
    private String value;
    private Integer orderNum;
}
