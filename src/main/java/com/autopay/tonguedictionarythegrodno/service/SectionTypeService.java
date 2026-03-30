package com.autopay.tonguedictionarythegrodno.service;

import com.autopay.tonguedictionarythegrodno.dto.SectionAttributeDTO;
import com.autopay.tonguedictionarythegrodno.dto.SectionTypeDTO;
import com.autopay.tonguedictionarythegrodno.entity.Language;
import com.autopay.tonguedictionarythegrodno.entity.SectionType;
import com.autopay.tonguedictionarythegrodno.repository.LanguageRepository;
import com.autopay.tonguedictionarythegrodno.repository.SectionAttributeRepository;
import com.autopay.tonguedictionarythegrodno.repository.SectionTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class SectionTypeService {

    private final SectionTypeRepository sectionTypeRepository;
    private final SectionAttributeRepository sectionAttributeRepository;
    private final LanguageRepository languageRepository;

    public List<SectionTypeDTO> getAllSectionTypes() {
        return sectionTypeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SectionTypeDTO> getSectionTypesByLanguage(Integer languageId) {
        return sectionTypeRepository.findByLanguageId(languageId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SectionTypeDTO getSectionTypeById(Integer id) {
        SectionType st = sectionTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SectionType not found: " + id));
        return convertToDTOWithAttributes(st);
    }

    public SectionTypeDTO createSectionType(SectionTypeDTO dto) {
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new RuntimeException("Language not found: " + dto.getLanguageId()));

        SectionType st = new SectionType();
        st.setCode(dto.getCode());
        st.setLanguage(language);
        st.setName(dto.getName());

        return convertToDTO(sectionTypeRepository.save(st));
    }

    public SectionTypeDTO updateSectionType(Integer id, SectionTypeDTO dto) {
        SectionType st = sectionTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SectionType not found: " + id));

        if (dto.getName() != null) st.setName(dto.getName());
        if (dto.getCode() != null) st.setCode(dto.getCode());

        return convertToDTO(sectionTypeRepository.save(st));
    }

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
