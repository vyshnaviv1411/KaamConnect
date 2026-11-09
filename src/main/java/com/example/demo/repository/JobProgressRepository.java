package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.JobProgressUpdate;

@Repository
public interface JobProgressRepository
        extends JpaRepository<JobProgressUpdate, Long> {

    List<JobProgressUpdate> findByJob_JobIdOrderByCreatedAtAsc(
            Long jobId);
}