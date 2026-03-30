package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.dto.SectionAttributeDTO;
import com.autopay.tonguedictionarythegrodno.service.SectionAttributeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/section-attributes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SectionAttributeController {

    private final SectionAttributeService sectionAttributeService;

    @GetMapping
    public ResponseEntity<List<SectionAttributeDTO>> getAttributesBySectionType(
            @RequestParam Integer sectionTypeId) {
        return ResponseEntity.ok(sectionAttributeService.getAttributesBySectionType(sectionTypeId));
    }

    @GetMapping("/by-language")
    public ResponseEntity<List<SectionAttributeDTO>> getAttributesBySectionTypeAndLanguage(
            @RequestParam Integer sectionTypeId,
            @RequestParam Integer languageId) {
        return ResponseEntity.ok(
                sectionAttributeService.getAttributesBySectionTypeAndLanguage(sectionTypeId, languageId));
    }

    @PostMapping
    public ResponseEntity<SectionAttributeDTO> createAttribute(@RequestBody SectionAttributeDTO dto) {
        return ResponseEntity.ok(sectionAttributeService.createAttribute(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SectionAttributeDTO> updateAttribute(
            @PathVariable Integer id,
            @RequestBody SectionAttributeDTO dto) {
        return ResponseEntity.ok(sectionAttributeService.updateAttribute(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttribute(@PathVariable Integer id) {
        sectionAttributeService.deleteAttribute(id);
        return ResponseEntity.noContent().build();
    }
}
