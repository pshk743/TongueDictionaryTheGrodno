package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryDTO {
    private Integer id;
    private Integer languageId;
    private Integer parentId;
    private String name;
    private String code;
    private String description;
    private List<CategoryDTO> children;
}
