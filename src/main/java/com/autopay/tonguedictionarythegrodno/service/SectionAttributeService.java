package com.autopay.tonguedictionarythegrodno.service;

import com.autopay.tonguedictionarythegrodno.dto.SectionAttributeDTO;
import com.autopay.tonguedictionarythegrodno.entity.Language;
import com.autopay.tonguedictionarythegrodno.entity.SectionAttribute;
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
public class SectionAttributeService {

    private final SectionAttributeRepository sectionAttributeRepository;
    private final SectionTypeRepository sectionTypeRepository;
    private final LanguageRepository languageRepository;

    public List<SectionAttributeDTO> getAttributesBySectionType(Integer sectionTypeId) {
        return sectionAttributeRepository
                .findBySectionTypeIdOrderByOrderNum(sectionTypeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SectionAttributeDTO> getAttributesBySectionTypeAndLanguage(Integer sectionTypeId, Integer languageId) {
        return sectionAttributeRepository
                .findBySectionTypeIdAndLanguageIdOrderByOrderNum(sectionTypeId, languageId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SectionAttributeDTO createAttribute(SectionAttributeDTO dto) {
        SectionType sectionType = sectionTypeRepository.findById(dto.getSectionTypeId())
                .orElseThrow(() -> new RuntimeException("SectionType not found: " + dto.getSectionTypeId()));
        Language language = languageRepository.findById(dto.getLanguageId())
                .orElseThrow(() -> new RuntimeException("Language not found: " + dto.getLanguageId()));

        SectionAttribute attr = new SectionAttribute();
        attr.setSectionType(sectionType);
        attr.setKey(dto.getKey());
        attr.setLanguage(language);
        attr.setValue(dto.getValue());
        attr.setOrderNum(dto.getOrderNum() != null ? dto.getOrderNum() : 0);

        return convertToDTO(sectionAttributeRepository.save(attr));
    }

    public SectionAttributeDTO updateAttribute(Integer id, SectionAttributeDTO dto) {
        SectionAttribute attr = sectionAttributeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SectionAttribute not found: " + id));

        attr.setKey(dto.getKey());
        attr.setValue(dto.getValue());
        attr.setOrderNum(dto.getOrderNum() != null ? dto.getOrderNum() : attr.getOrderNum());

        if (dto.getLanguageId() != null) {
            Language language = languageRepository.findById(dto.getLanguageId())
                    .orElseThrow(() -> new RuntimeException("Language not found: " + dto.getLanguageId()));
            attr.setLanguage(language);
        }

        return convertToDTO(sectionAttributeRepository.save(attr));
    }

    public void deleteAttribute(Integer id) {
        sectionAttributeRepository.deleteById(id);
    }

    public void deleteAttributesBySectionType(Integer sectionTypeId) {
        sectionAttributeRepository.deleteBySectionTypeId(sectionTypeId);
    }

    private SectionAttributeDTO convertToDTO(SectionAttribute attr) {
        return new SectionAttributeDTO(
                attr.getId(),
                attr.getSectionType().getId(),
                attr.getSectionType().getName(),
                attr.getKey(),
                attr.getLanguage().getId(),
                attr.getValue(),
                attr.getOrderNum()
        );
    }
}
