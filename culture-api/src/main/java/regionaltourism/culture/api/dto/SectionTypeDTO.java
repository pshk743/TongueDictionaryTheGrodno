package regionaltourism.culture.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SectionTypeDTO {
    private Integer id;
    private String code;
    private Integer languageId;
    private String name;
    private List<SectionAttributeDTO> attributes;
}
