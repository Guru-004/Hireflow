package com.guru.hireflow.repository;

import com.guru.hireflow.entity.ApplicationStatus;
import com.guru.hireflow.entity.JobApplication;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    // Get all applications belonging to a specific user
    List<JobApplication> findByUser_Id(Long userId);

    // Search applications by company name
    List<JobApplication> findByUser_IdAndCompanyContainingIgnoreCase(
            Long userId, String company);

    // Filter applications by status
    List<JobApplication> findByUser_IdAndStatus(
            Long userId, ApplicationStatus status);

    // Sort applications
    List<JobApplication> findByUser_Id(Long userId, Sort sort);

    // Pagination
    Page<JobApplication> findByUser_Id(Long userId, Pageable pageable);

    // Pagination with company search
    Page<JobApplication> findByUser_IdAndCompanyContainingIgnoreCase(
            Long userId, String company, Pageable pageable);

    // Pagination with status filter
    Page<JobApplication> findByUser_IdAndStatus(
            Long userId, ApplicationStatus status, Pageable pageable);

    // Search, filter and paginate applications together
    @Query("""
        SELECT a FROM JobApplication a
        WHERE a.user.id = :userId
        AND (:status IS NULL OR a.status = :status)
        AND (
            :search IS NULL OR :search = ''
            OR LOWER(a.company) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(a.position) LIKE LOWER(CONCAT('%', :search, '%'))
            OR LOWER(a.location) LIKE LOWER(CONCAT('%', :search, '%'))
        )
        """)
    Page<JobApplication> findApplicationsWithFilters(
            @Param("userId") Long userId,
            @Param("search") String search,
            @Param("status") ApplicationStatus status,
            Pageable pageable
    );
}
 
    

