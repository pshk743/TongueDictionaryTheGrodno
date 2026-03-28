package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MediaDTO {
    private Integer id;
    private String mediaType;   // code из media_types
    private Integer languageId; // language_id FK
    private String description;
    private String url;
}
