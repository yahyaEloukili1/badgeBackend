package com.port.laayounebadge.controller;

import com.port.laayounebadge.dto.BadgeResponse;
import com.port.laayounebadge.entity.Badge;
import com.port.laayounebadge.service.BadgePdfService;
import com.port.laayounebadge.service.BadgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/badges")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BadgeController {

    private final BadgeService badgeService;
    private final BadgePdfService badgePdfService;

    @PostMapping("/generate/{personnelId}")
    public ResponseEntity<BadgeResponse> generate(@PathVariable Long personnelId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(badgeService.generate(personnelId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BadgeResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(badgeService.findById(id));
    }

    @GetMapping("/personnel/{personnelId}")
    public ResponseEntity<List<BadgeResponse>> findByPersonnel(@PathVariable Long personnelId) {
        return ResponseEntity.ok(badgeService.findByPersonnelId(personnelId));
    }

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        Badge badge = badgeService.getBadgeOrThrow(id);
        byte[] pdf = badgePdfService.generateBadgePdf(badge);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment",
                "badge_" + badge.getPersonnel().getNumOrdre() + ".pdf");
        headers.setContentLength(pdf.length);

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @PatchMapping("/{id}/revoke")
    public ResponseEntity<BadgeResponse> revoke(@PathVariable Long id) {
        return ResponseEntity.ok(badgeService.revoke(id));
    }

    @PatchMapping("/{id}/reactivate")
    public ResponseEntity<BadgeResponse> reactivate(@PathVariable Long id) {
        return ResponseEntity.ok(badgeService.reactivate(id));
    }

    @PatchMapping("/{id}/lost")
    public ResponseEntity<BadgeResponse> markLost(@PathVariable Long id) {
        return ResponseEntity.ok(badgeService.markLost(id));
    }
}
