package com.port.laayounebadge.controller;

import com.port.laayounebadge.dto.PersonnelRequest;
import com.port.laayounebadge.dto.PersonnelResponse;
import com.port.laayounebadge.service.PersonnelService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/personnels")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PersonnelController {

    private final PersonnelService personnelService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PersonnelResponse> create(
            @RequestPart("data") @Valid PersonnelRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return ResponseEntity.status(HttpStatus.CREATED).body(personnelService.create(request, photo));
    }

    @GetMapping
    public ResponseEntity<List<PersonnelResponse>> findAll() {
        return ResponseEntity.ok(personnelService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonnelResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(personnelService.findById(id));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PersonnelResponse> update(
            @PathVariable Long id,
            @RequestPart("data") @Valid PersonnelRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo) {
        return ResponseEntity.ok(personnelService.update(id, request, photo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        personnelService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/disable")
    public ResponseEntity<PersonnelResponse> disable(@PathVariable Long id) {
        return ResponseEntity.ok(personnelService.disable(id));
    }

    @PatchMapping("/{id}/enable")
    public ResponseEntity<PersonnelResponse> enable(@PathVariable Long id) {
        return ResponseEntity.ok(personnelService.enable(id));
    }
}
