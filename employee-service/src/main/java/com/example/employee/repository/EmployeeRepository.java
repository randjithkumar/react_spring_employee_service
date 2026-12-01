
package com.example.employee.repository;

import com.example.employee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface EmployeeRepository
        extends JpaRepository<Employee, UUID> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(
        String email,
        UUID id
    );

    @Query("""
    SELECT e
    FROM Employee e
    WHERE LOWER(e.name) LIKE
        LOWER(CONCAT('%', :search, '%'))
       OR LOWER(e.email) LIKE
        LOWER(CONCAT('%', :search, '%'))
       OR LOWER(e.department) LIKE
        LOWER(CONCAT('%', :search, '%'))
    """)
    Page<Employee> searchEmployees(
            @Param("search") String search,
            Pageable pageable
    );
}
