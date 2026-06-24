package com.port.laayounebadge.controller;

import com.port.laayounebadge.dto.VerificationRequest;
import com.port.laayounebadge.dto.VerificationResponse;
import com.port.laayounebadge.service.VerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/verification")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VerificationController {

    private final VerificationService verificationService;

    @PostMapping("/scan")
    public ResponseEntity<VerificationResponse> scan(@RequestBody @Valid VerificationRequest request) {
        return ResponseEntity.ok(verificationService.scan(request));
    }
}
