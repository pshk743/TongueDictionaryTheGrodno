package regionaltourism.culture.service.impl;

import regionaltourism.culture.service.SectionTypeService;

import regionaltourism.culture.api.dto.SectionAttributeDTO;
import regionaltourism.culture.api.dto.SectionTypeDTO;
import regionaltourism.culture.entity.Language;
import regionaltourism.culture.entity.SectionType;
import regionaltourism.culture.repository.LanguageRepository;
import regionaltourism.culture.repository.SectionAttributeRepository;
import regionaltourism.culture.repository.SectionTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SectionTypeServiceImpl implements SectionTypeService {

    private final SectionTypeRepository sectionTypeRepository;
    private final SectionAttributeRepository sectionAttributeRepository;
    private final LanguageRepository languageRepository;

    @Override
    public List<SectionTypeDTO> getAllSectionTypes() {
        return sectionTypeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SectionTypeDTO> getSectionTypesByLanguage(Integer languageId) {
        return sectionTypeRepository.findByLanguageId(languageId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SectionTypeDTO getSectionTypeById(Integer id) {
        SectionType st = sectionTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SectionType not found: " + id));
        return convertToDTOWithAttributes(st);
    }

    @Override
    public SectionTypeDTO createSectionType(SectionTypeDTO dto) {
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new RuntimeException("Language not found: " + dto.getLanguageId()));

        SectionType st = new SectionType();
        st.setCode(dto.getCode());
        st.setLanguage(language);
        st.setName(dto.getName());

        return convertToDTO(sectionTypeRepository.save(st));
    }

    @Override
    public SectionTypeDTO updateSectionType(Integer id, SectionTypeDTO dto) {
        SectionType st = sectionTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SectionType not found: " + id));

        if (dto.getName() != null) st.setName(dto.getName());
        if (dto.getCode() != null) st.setCode(dto.getCode());

        return convertToDTO(sectionTypeRepository.save(st));
    }

    @Override
    public void deleteSectionType(Integer id) {
        sectionTypeRepository.deleteById(id);
    }

    private SectionTypeDTO convertToDTO(SectionType st) {
        return new SectionTypeDTO(
                st.getId(),
                st.getCode(),
                st.getLanguage().getId(),
                st.getName(),
                null
        );
    }

    private SectionTypeDTO convertToDTOWithAttributes(SectionType st) {
        List<SectionAttributeDTO> attributes = sectionAttributeRepository
                .findBySectionTypeIdOrderByOrderNum(st.getId())
                .stream()
                .map(attr -> new SectionAttributeDTO(
                        attr.getId(),
                        st.getId(),
                        st.getName(),
                        attr.getKey(),
                        attr.getLanguage().getId(),
                        attr.getValue(),
                        attr.getOrderNum()
                ))
                .collect(Collectors.toList());

        return new SectionTypeDTO(
                st.getId(),
                st.getCode(),
                st.getLanguage().getId(),
                st.getName(),
                attributes
        );
    }
}
