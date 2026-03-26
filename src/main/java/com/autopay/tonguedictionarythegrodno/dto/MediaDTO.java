package com.autopay.tonguedictionarythegrodno.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MediaDTO {
    private Integer id;
    private String mediaType;
    private String description;
    private String url;
}
