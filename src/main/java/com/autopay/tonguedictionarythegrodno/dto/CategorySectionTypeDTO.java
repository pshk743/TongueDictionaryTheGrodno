package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategorySectionTypeDTO {
    private Integer id;
    private Integer categoryId;
    private String categoryName;
    private Integer sectionTypeId;
    private String sectionTypeName;
    private Integer orderNum;
    private Boolean isRequired;
}
