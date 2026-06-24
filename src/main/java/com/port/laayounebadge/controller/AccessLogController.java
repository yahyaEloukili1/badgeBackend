package com.port.laayounebadge.controller;

import com.port.laayounebadge.dto.AccessLogRequest;
import com.port.laayounebadge.dto.AccessLogResponse;
import com.port.laayounebadge.service.AccessLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/access-logs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AccessLogController {

    private final AccessLogService accessLogService;

    @PostMapping("/scan")
    public ResponseEntity<AccessLogResponse> scan(@RequestBody @Valid AccessLogRequest request) {
        return ResponseEntity.ok(accessLogService.scan(request));
    }

    @GetMapping
    public ResponseEntity<List<AccessLogResponse>> getAll() {
        return ResponseEntity.ok(accessLogService.getAll());
    }

    @GetMapping("/personnel/{personnelId}")
    public ResponseEntity<List<AccessLogResponse>> getByPersonnel(@PathVariable Long personnelId) {
        return ResponseEntity.ok(accessLogService.getByPersonnel(personnelId));
    }
}