
package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.AdminAccountAction;

@Repository
public interface AdminAccountActionRepository
        extends JpaRepository<AdminAccountAction, Long> {

    // Customer account history
    List<AdminAccountAction>
    findByCustomer_UserIdOrderByActionAtDesc(Long customerId);

    // Worker account history
    List<AdminAccountAction>
    findByWorker_UserIdOrderByActionAtDesc(Long workerId);
}
