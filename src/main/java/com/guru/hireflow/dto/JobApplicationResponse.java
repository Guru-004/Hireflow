package com.guru.hireflow.dto;

import com.guru.hireflow.entity.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class JobApplicationResponse {

    private Long id;
    private String company;
    private String position;
    private String location;
    private BigDecimal salary;
    private String jobDescription;
    private ApplicationStatus status;
    private LocalDate applicationDate;
    private LocalDate followUpDate;
    private LocalDate interviewDate;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public JobApplicationResponse() {
    }

    public JobApplicationResponse(
            Long id,
            String company,
            String position,
            String location,
            BigDecimal salary,
            String jobDescription,
            ApplicationStatus status,
            LocalDate applicationDate,
            LocalDate followUpDate,
            LocalDate interviewDate,
            String notes,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.company = company;
        this.position = position;
        this.location = location;
        this.salary = salary;
        this.jobDescription = jobDescription;
        this.status = status;
        this.applicationDate = applicationDate;
        this.followUpDate = followUpDate;
        this.interviewDate = interviewDate;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters

    public Long getId() {
        return id;
    }

    public String getCompany() {
        return company;
    }

    public String getPosition() {
        return position;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getJobDescription() {
        return jobDescription;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public LocalDate getInterviewDate() {
        return interviewDate;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}