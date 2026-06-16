package regionaltourism.culture.controller;

import regionaltourism.culture.entity.MediaType;
import regionaltourism.culture.repository.MediaTypeRepository;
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
