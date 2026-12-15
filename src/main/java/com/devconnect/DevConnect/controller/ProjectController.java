package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.ProjectCreateRequestDto;
import com.devconnect.DevConnect.dto.ProjectPatchRequestDto;
import com.devconnect.DevConnect.dto.ProjectPutRequestDto;
import com.devconnect.DevConnect.dto.ProjectResponseDto;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * REST controller exposing CRUD and search endpoints for projects.
 */
@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDto>> getAllProjects() {
        List<ProjectResponseDto> projects = projectService.getAllProjects();
        if (projects == null || projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProjectById(@PathVariable Long id) {
        return handle(() -> ResponseEntity.ok(projectService.getProjectById(id)));
    }

    @GetMapping("/search")
    public ResponseEntity<?> getProjectsBySkill(@RequestParam String skill) {
        return handle(() -> {
            List<ProjectResponseDto> projects = projectService.getProjectsBySkill(skill);
            if (projects == null || projects.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(projects);
        });
    }

    @GetMapping("/developer/{developerId}")
    public ResponseEntity<?> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return handle(() -> {
            List<ProjectResponseDto> projects = projectService.getProjectsByDeveloperId(developerId);
            if (projects == null || projects.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(projects);
        });
    }

    @PostMapping
    public ResponseEntity<?> createProject(@RequestBody ProjectCreateRequestDto request) {
        return handle(() -> {
            ProjectResponseDto created = projectService.createProject(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        });
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> replaceProject(@PathVariable Long id,
                                            @RequestBody ProjectPutRequestDto request) {
        return handle(() -> ResponseEntity.ok(projectService.replaceProject(id, request)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id,
                                           @RequestBody ProjectPatchRequestDto request) {
        return handle(() -> ResponseEntity.ok(projectService.updateProject(id, request)));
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
