package com.gradnexa.wear.controller;

import com.gradnexa.wear.dto.ApiResponse;
import com.gradnexa.wear.dto.DesignTemplateDto;
import com.gradnexa.wear.entity.DesignTemplate;
import com.gradnexa.wear.repository.DesignTemplateRepository;
import com.gradnexa.wear.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class DesignController {

    private final DesignTemplateRepository designTemplateRepository;
    private final CloudinaryService cloudinaryService;

    // ── PUBLIC — users browse design library ──────────────────────────────────

    @GetMapping("/api/designs")
    public ResponseEntity<ApiResponse<List<DesignTemplateDto>>> getDesigns(
            @RequestParam(required = false) String category) {

        List<DesignTemplate> designs = (category != null && !category.isBlank())
                ? designTemplateRepository.findByCategoryAndActiveTrue(category)
                : designTemplateRepository.findByActiveTrue();

        return ResponseEntity.ok(ApiResponse.success(designs.stream()
                .map(this::toDto).collect(Collectors.toList())));
    }

    // ── USER — upload their own custom design to Cloudinary ───────────────────

    @PostMapping("/api/designs/upload")
    public ResponseEntity<ApiResponse<String>> uploadUserDesign(
            @RequestParam("file") MultipartFile file) {
        try {
            String url = cloudinaryService.uploadImage(file);
            return ResponseEntity.ok(ApiResponse.success("Uploaded", url));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Upload failed: " + e.getMessage()));
        }
    }

    // ── ADMIN — manage design library ─────────────────────────────────────────

    @PostMapping("/api/admin/designs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DesignTemplateDto>> createDesign(
            @RequestParam("file") MultipartFile file,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String category) {
        try {
            String url = cloudinaryService.uploadImage(file);
            DesignTemplate d = DesignTemplate.builder()
                    .name(name)
                    .description(description)
                    .imageUrl(url)
                    .category(category)
                    .active(true)
                    .build();
            designTemplateRepository.save(d);
            return ResponseEntity.ok(ApiResponse.success("Design added", toDto(d)));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Failed: " + e.getMessage()));
        }
    }

    @GetMapping("/api/admin/designs")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<DesignTemplateDto>>> getAllDesigns() {
        return ResponseEntity.ok(ApiResponse.success(
                designTemplateRepository.findAll().stream()
                        .map(this::toDto).collect(Collectors.toList())));
    }

    @DeleteMapping("/api/admin/designs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDesign(@PathVariable Long id) {
        designTemplateRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.success("Deleted", null));
    }

    @PatchMapping("/api/admin/designs/{id}/toggle")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DesignTemplateDto>> toggleDesign(@PathVariable Long id) {
        DesignTemplate d = designTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        d.setActive(!d.isActive());
        designTemplateRepository.save(d);
        return ResponseEntity.ok(ApiResponse.success(toDto(d)));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private DesignTemplateDto toDto(DesignTemplate d) {
        return DesignTemplateDto.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .imageUrl(d.getImageUrl())
                .category(d.getCategory())
                .active(d.isActive())
                .createdAt(d.getCreatedAt())
                .build();
    }
}