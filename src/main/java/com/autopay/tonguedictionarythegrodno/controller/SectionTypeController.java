package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.SectionTypeDTO;
import com.autopay.tonguedictionarythegrodno.service.SectionTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/section-types")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SectionTypeController {

    private final SectionTypeService sectionTypeService;

    @GetMapping
    public ResponseEntity<List<SectionTypeDTO>> getSectionTypesByLanguage(@RequestParam Integer languageId) {
        return ResponseEntity.ok(sectionTypeService.getSectionTypesByLanguage(languageId));
    }

    @GetMapping("/all")
    public ResponseEntity<List<SectionTypeDTO>> getAllSectionTypes() {
        return ResponseEntity.ok(sectionTypeService.getAllSectionTypes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SectionTypeDTO> getSectionType(@PathVariable Integer id) {
        return ResponseEntity.ok(sectionTypeService.getSectionTypeById(id));
    }

    @PostMapping
    public ResponseEntity<SectionTypeDTO> createSectionType(@RequestBody SectionTypeDTO dto) {
        return ResponseEntity.ok(sectionTypeService.createSectionType(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SectionTypeDTO> updateSectionType(
            @PathVariable Integer id,
            @RequestBody SectionTypeDTO dto) {
        return ResponseEntity.ok(sectionTypeService.updateSectionType(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSectionType(@PathVariable Integer id) {
        sectionTypeService.deleteSectionType(id);
        return ResponseEntity.noContent().build();
    }
}
