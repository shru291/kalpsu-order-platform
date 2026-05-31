package com.shruti.orderplatform.repository;

import com.shruti.orderplatform.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Spring auto-generates the SQL for this — no query needed
    Optional<Customer> findByEmail(String email);
}