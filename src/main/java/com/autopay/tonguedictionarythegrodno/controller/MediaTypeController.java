package com.autopay.tonguedictionarythegrodno.controller;

import com.autopay.tonguedictionarythegrodno.entity.MediaType;
import com.autopay.tonguedictionarythegrodno.repository.MediaTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/media-types")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MediaTypeController {

    private final MediaTypeRepository mediaTypeRepository;

    @GetMapping
    public ResponseEntity<List<MediaType>> getAllMediaTypes() {
        return ResponseEntity.ok(mediaTypeRepository.findAll());
    }
}
