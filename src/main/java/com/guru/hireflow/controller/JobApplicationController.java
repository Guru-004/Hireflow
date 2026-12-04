package com.guru.hireflow.controller;

import com.guru.hireflow.dto.JobApplicationRequest;
import com.guru.hireflow.dto.JobApplicationResponse;
import com.guru.hireflow.entity.ApplicationStatus;
import com.guru.hireflow.service.JobApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/applications")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;

    public JobApplicationController(JobApplicationService jobApplicationService) {
        this.jobApplicationService = jobApplicationService;
    }

    @PostMapping
    public ResponseEntity<JobApplicationResponse> createApplication(
            @Valid @RequestBody JobApplicationRequest request,
            Authentication authentication) {

        JobApplicationResponse response =
                jobApplicationService.createApplication(
                        request,
                        authentication.getName()
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getAllApplications(
            Authentication authentication) {

        List<JobApplicationResponse> applications =
                jobApplicationService.getAllApplications(
                        authentication.getName()
                );

        return ResponseEntity.ok(applications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getApplicationById(
            @PathVariable Long id,
            Authentication authentication) {

        JobApplicationResponse response =
                jobApplicationService.getApplicationById(
                        id,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> updateApplication(
            @PathVariable Long id,
            @Valid @RequestBody JobApplicationRequest request,
            Authentication authentication) {

        JobApplicationResponse response =
                jobApplicationService.updateApplication(
                        id,
                        request,
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteApplication(
            @PathVariable Long id,
            Authentication authentication) {

        jobApplicationService.deleteApplication(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
public List<JobApplicationResponse> searchApplications(
        @RequestParam String company,
        Authentication authentication) {

    String email = authentication.getName();

    return jobApplicationService.searchApplications(email, company);
}/*/search → our search endpoint
?company=Google → the search term
Authentication → identifies the currently logged-in user
Service → searches only that user's applications */

@GetMapping("/filter")
public List<JobApplicationResponse> filterByStatus(
        @RequestParam ApplicationStatus status,
        Authentication authentication) {

    String email = authentication.getName();

    return jobApplicationService.filterByStatus(email, status);
}

@GetMapping("/sort")
public List<JobApplicationResponse> sortApplications(
        @RequestParam(defaultValue = "applicationDate") String sortBy,
        @RequestParam(defaultValue = "desc") String direction,
        Authentication authentication) {

    String email = authentication.getName();

    return jobApplicationService.sortApplications(
            email, sortBy, direction);
}/*No parameters → newest applications first.
sortBy=salary&direction=desc → highest salary first.
sortBy=company&direction=asc → alphabetical order. */

@GetMapping("/page")
public Page<JobApplicationResponse> getApplicationsPaginated(
        Authentication authentication,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "5") int size,
        @RequestParam(defaultValue = "applicationDate") String sortBy,
        @RequestParam(defaultValue = "desc") String direction,
        @RequestParam(required = false) String search,
        @RequestParam(required = false) ApplicationStatus status) {

    return jobApplicationService.getApplicationsPaginated(
            authentication.getName(),
            page,
            size,
            sortBy,
            direction,
            search,
            status
    );
}/*It gives us configurable pagination:
Parameter	Default	                Meaning
page	        0	                First page
size	        5	                Five records per page
sortBy	        applicationDate	        Sort field
direction	desc	                Newest first */
}
