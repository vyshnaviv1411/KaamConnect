package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.WorkerPortfolio;

@Repository
public interface WorkerPortfolioRepository
        extends JpaRepository<WorkerPortfolio, Long> {

    List<WorkerPortfolio> findByWorkerProfileWorkerProfileId(
            Long workerProfileId);

    Optional<WorkerPortfolio>
    findByPortfolioIdAndWorkerProfileWorkerProfileId(
            Long portfolioId,
            Long workerProfileId);
}