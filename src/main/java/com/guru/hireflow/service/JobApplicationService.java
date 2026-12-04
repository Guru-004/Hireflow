
package com.guru.hireflow.service;

import java.util.List;
import java.time.LocalDate;

import com.guru.hireflow.dto.JobApplicationRequest;
import com.guru.hireflow.dto.JobApplicationResponse;
import com.guru.hireflow.entity.ApplicationStatus;
import com.guru.hireflow.entity.JobApplication;
import com.guru.hireflow.entity.User;
import com.guru.hireflow.repository.JobApplicationRepository;
import com.guru.hireflow.repository.UserRepository;

import org.springframework.stereotype.Service;

import com.guru.hireflow.exception.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class JobApplicationService {

    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            UserRepository userRepository) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.userRepository = userRepository;
    }

    // Finds the authenticated user.
    private User getUser(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        return user;
    }

    // Finds an application and verifies that it belongs to the logged-in user.
    private JobApplication getUserApplication(
            Long applicationId, User user) {

        JobApplication application = jobApplicationRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Application not found"));

        if (!application.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Application not found");
        }

        return application;
    }

    // Validates application-related dates.
    private void validateDates(
            LocalDate applicationDate,
            LocalDate followUpDate,
            LocalDate interviewDate) {

        if (followUpDate != null &&
                followUpDate.isBefore(applicationDate)) {

            throw new IllegalArgumentException(
                    "Follow-up date cannot be before application date");
        }

        if (interviewDate != null &&
                interviewDate.isBefore(applicationDate)) {

            throw new IllegalArgumentException(
                    "Interview date cannot be before application date");
        }
    }

    public JobApplicationResponse createApplication(
            JobApplicationRequest request,
            String email) {

        User user = getUser(email);

        LocalDate applicationDate =
                request.getApplicationDate() != null
                        ? request.getApplicationDate()
                        : LocalDate.now();

        validateDates(
                applicationDate,
                request.getFollowUpDate(),
                request.getInterviewDate()
        );

        JobApplication application = new JobApplication();

        application.setCompany(request.getCompany());
        application.setPosition(request.getPosition());
        application.setLocation(request.getLocation());
        application.setSalary(request.getSalary());
        application.setJobDescription(request.getJobDescription());

        application.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : ApplicationStatus.APPLIED
        );

        application.setApplicationDate(applicationDate);

        application.setFollowUpDate(request.getFollowUpDate());
        application.setInterviewDate(request.getInterviewDate());
        application.setNotes(request.getNotes());

        application.setUser(user);

        JobApplication savedApplication =
                jobApplicationRepository.save(application);

        return new JobApplicationResponse(
                savedApplication.getId(),
                savedApplication.getCompany(),
                savedApplication.getPosition(),
                savedApplication.getLocation(),
                savedApplication.getSalary(),
                savedApplication.getJobDescription(),
                savedApplication.getStatus(),
                savedApplication.getApplicationDate(),
                savedApplication.getFollowUpDate(),
                savedApplication.getInterviewDate(),
                savedApplication.getNotes(),
                savedApplication.getCreatedAt(),
                savedApplication.getUpdatedAt()
        );
    }

    public List<JobApplicationResponse> getAllApplications(String email) {

        User user = getUser(email);

        List<JobApplication> applications =
                jobApplicationRepository.findByUser_Id(user.getId());

        return applications.stream()
                .map(application -> new JobApplicationResponse(
                        application.getId(),
                        application.getCompany(),
                        application.getPosition(),
                        application.getLocation(),
                        application.getSalary(),
                        application.getJobDescription(),
                        application.getStatus(),
                        application.getApplicationDate(),
                        application.getFollowUpDate(),
                        application.getInterviewDate(),
                        application.getNotes(),
                        application.getCreatedAt(),
                        application.getUpdatedAt()
                ))
                .toList();
    }

    // Important: We must never retrieve every user's applications and expose them.
    // This method will query by the current user's ID.

    /*
    findByEmail(email) → identifies the logged-in user.

    findByUser_Id(user.getId()) → fetches only that user's applications.

    .stream() → allows us to process the list of applications.

    .map(...) → converts each database entity into a response DTO.

    .toList() → collects all converted DTOs into a list.
    */

    public JobApplicationResponse getApplicationById(
            Long applicationId, String email) {

        User user = getUser(email);

        JobApplication application =
                getUserApplication(applicationId, user);

        return new JobApplicationResponse(
                application.getId(),
                application.getCompany(),
                application.getPosition(),
                application.getLocation(),
                application.getSalary(),
                application.getJobDescription(),
                application.getStatus(),
                application.getApplicationDate(),
                application.getFollowUpDate(),
                application.getInterviewDate(),
                application.getNotes(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }

    public JobApplicationResponse updateApplication(
            Long applicationId,
            JobApplicationRequest request,
            String email) {

        User user = getUser(email);

        JobApplication application =
                getUserApplication(applicationId, user);

        LocalDate applicationDate =
                request.getApplicationDate() != null
                        ? request.getApplicationDate()
                        : application.getApplicationDate();

        validateDates(
                applicationDate,
                request.getFollowUpDate(),
                request.getInterviewDate()
        );

        application.setCompany(request.getCompany());
        application.setPosition(request.getPosition());
        application.setLocation(request.getLocation());
        application.setSalary(request.getSalary());
        application.setJobDescription(request.getJobDescription());

        application.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : application.getStatus()
        );

        application.setApplicationDate(applicationDate);

        application.setFollowUpDate(request.getFollowUpDate());
        application.setInterviewDate(request.getInterviewDate());
        application.setNotes(request.getNotes());

        JobApplication updatedApplication =
                jobApplicationRepository.save(application);

        return new JobApplicationResponse(
                updatedApplication.getId(),
                updatedApplication.getCompany(),
                updatedApplication.getPosition(),
                updatedApplication.getLocation(),
                updatedApplication.getSalary(),
                updatedApplication.getJobDescription(),
                updatedApplication.getStatus(),
                updatedApplication.getApplicationDate(),
                updatedApplication.getFollowUpDate(),
                updatedApplication.getInterviewDate(),
                updatedApplication.getNotes(),
                updatedApplication.getCreatedAt(),
                updatedApplication.getUpdatedAt()
        );
    }

    public void deleteApplication(Long applicationId, String email) {

        User user = getUser(email);

        JobApplication application =
                getUserApplication(applicationId, user);

        jobApplicationRepository.delete(application);
    }

    public List<JobApplicationResponse> searchApplications(
            String email, String company) {

        User user = getUser(email);

        List<JobApplication> applications =
                jobApplicationRepository.findByUser_IdAndCompanyContainingIgnoreCase(
                        user.getId(), company);

        return applications.stream()
                .map(application -> new JobApplicationResponse(
                        application.getId(),
                        application.getCompany(),
                        application.getPosition(),
                        application.getLocation(),
                        application.getSalary(),
                        application.getJobDescription(),
                        application.getStatus(),
                        application.getApplicationDate(),
                        application.getFollowUpDate(),
                        application.getInterviewDate(),
                        application.getNotes(),
                        application.getCreatedAt(),
                        application.getUpdatedAt()
                ))
                .toList();

    }/*Identifies the logged-in user through their email.
    Searches only that user's applications.
    Searches company names without case sensitivity.
    Allows partial matching.
    Converts the entities into response DTOs. */

    public List<JobApplicationResponse> filterByStatus(
            String email, ApplicationStatus status) {

        User user = getUser(email);

        List<JobApplication> applications =
                jobApplicationRepository.findByUser_IdAndStatus(
                        user.getId(), status);

        return applications.stream()
                .map(application -> new JobApplicationResponse(
                        application.getId(),
                        application.getCompany(),
                        application.getPosition(),
                        application.getLocation(),
                        application.getSalary(),
                        application.getJobDescription(),
                        application.getStatus(),
                        application.getApplicationDate(),
                        application.getFollowUpDate(),
                        application.getInterviewDate(),
                        application.getNotes(),
                        application.getCreatedAt(),
                        application.getUpdatedAt()
                ))
                .toList();

    }/*Identifies the logged-in user.
    Queries the database for applications belonging to that user with the requested status.
    Converts the results into DTOs.
    Returns them as a list. */

    public List<JobApplicationResponse> sortApplications(
            String email, String sortBy, String direction) {

        if (sortBy == null ||
                !List.of("applicationDate", "salary", "company").contains(sortBy)) {

            throw new IllegalArgumentException("Invalid sort field");
        }

        if (direction == null ||
                (!direction.equalsIgnoreCase("asc") &&
                 !direction.equalsIgnoreCase("desc"))) {

            throw new IllegalArgumentException("Invalid sort direction");
        }

        User user = getUser(email);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        List<JobApplication> applications =
                jobApplicationRepository.findByUser_Id(user.getId(), sort);

        return applications.stream()
                .map(application -> new JobApplicationResponse(
                        application.getId(),
                        application.getCompany(),
                        application.getPosition(),
                        application.getLocation(),
                        application.getSalary(),
                        application.getJobDescription(),
                        application.getStatus(),
                        application.getApplicationDate(),
                        application.getFollowUpDate(),
                        application.getInterviewDate(),
                        application.getNotes(),
                        application.getCreatedAt(),
                        application.getUpdatedAt()
                ))
                .toList();
    }

    public Page<JobApplicationResponse> getApplicationsPaginated(
            String email,
            int page,
            int size,
            String sortBy,
            String direction,
            String search,
            ApplicationStatus status) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (sortBy == null ||
                !List.of("applicationDate", "salary", "company", "createdAt")
                        .contains(sortBy)) {

            throw new IllegalArgumentException("Invalid sort field");
        }

        if (direction == null ||
                (!direction.equalsIgnoreCase("asc") &&
                 !direction.equalsIgnoreCase("desc"))) {

            throw new IllegalArgumentException("Invalid sort direction");
        }

        User user = getUser(email);

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<JobApplication> applications =
                jobApplicationRepository.findApplicationsWithFilters(
                        user.getId(), search, status, pageable
                );

        return applications.map(application -> new JobApplicationResponse(
                application.getId(),
                application.getCompany(),
                application.getPosition(),
                application.getLocation(),
                application.getSalary(),
                application.getJobDescription(),
                application.getStatus(),
                application.getApplicationDate(),
                application.getFollowUpDate(),
                application.getInterviewDate(),
                application.getNotes(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        ));
    }
}
/*PageRequest.of(page, size, sort) constructs our pagination request.
For example:
PageRequest.of(0, 5, sort)
means first page, 5 records, sorted according to the specified rule */

