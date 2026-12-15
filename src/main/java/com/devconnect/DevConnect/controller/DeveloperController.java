package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.DeveloperCreateRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPatchRequestDto;
import com.devconnect.DevConnect.dto.DeveloperPutRequestDto;
import com.devconnect.DevConnect.dto.DeveloperResponseDto;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDto>> getAllDevelopers() {
        List<DeveloperResponseDto> allDevelopers = developerService.getAllDevelopers();
        if (allDevelopers == null || allDevelopers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(allDevelopers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDeveloperById(@PathVariable Long id) {
        return handle(() -> ResponseEntity.ok(developerService.getDeveloperById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<?> getDevelopersBySkill(@RequestParam String skill) {
        return handle(() -> {
            List<DeveloperResponseDto> developersWithSkill = developerService.getDevelopersBySkill(skill);
            if (developersWithSkill == null || developersWithSkill.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(developersWithSkill);
        });
    }

    @PostMapping
    public ResponseEntity<?> createDeveloper(@RequestBody DeveloperCreateRequestDto request) {
        return handle(() -> {
            DeveloperResponseDto created = developerService.createDeveloper(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        });
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody DeveloperPutRequestDto request) {
        return handle(() -> ResponseEntity.ok(developerService.replaceDeveloper(id, request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateDeveloper(
            @PathVariable Long id,
            @RequestBody DeveloperPatchRequestDto request) {
        return handle(() -> ResponseEntity.ok(developerService.updateDeveloper(id, request)));
    }

    private ResponseEntity<?> handle(Supplier<ResponseEntity<?>> action) {
        try {
            return action.get();
        } catch (EntityNotFoundException ex) {
            return errorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
        } catch (IllegalStateException ex) {
            return errorResponse(HttpStatus.CONFLICT, ex.getMessage());
        } catch (IllegalArgumentException ex) {
            return errorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    private ResponseEntity<Map<String, Object>> errorResponse(HttpStatus status, String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", (message != null && !message.isBlank()) ? message : status.getReasonPhrase());
        return ResponseEntity.status(status).body(body);
    }
}
