
package com.example.employee.service;

import com.example.employee.dto.EmployeeRequest;
import com.example.employee.entity.Employee;
import com.example.employee.repository.EmployeeRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    // READ ALL
    public List<Employee> getAllEmployees() {

        return repository.findAll(
            Sort.by("name").ascending()
        );
    }

    // READ BY ID
    public Employee getEmployeeById(UUID id) {

        return repository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Employee not found"
                )
            );
    }

    // CREATE
    @Transactional
    public Employee createEmployee(EmployeeRequest request) {

        String email = normalizeEmail(request.email());

        if (repository.existsByEmail(email)) {
            throw duplicateEmailException();
        }

        Employee employee = new Employee(
            request.name(),
            email,
            request.department()
        );

        return repository.saveAndFlush(employee);
    }

    // UPDATE
    @Transactional
    public Employee updateEmployee(
            UUID id,
            EmployeeRequest request) {

        Employee employee = getEmployeeById(id);

        String email = normalizeEmail(request.email());

        if (repository.existsByEmailAndIdNot(email, id)) {
            throw duplicateEmailException();
        }

        employee.setName(request.name());
        employee.setEmail(email);
        employee.setDepartment(request.department());

        return repository.saveAndFlush(employee);
    }

    // DELETE
    @Transactional
    public void deleteEmployee(UUID id) {

        Employee employee = getEmployeeById(id);

        repository.delete(employee);
    }

    private String normalizeEmail(String email) {

        return email.strip()
            .toLowerCase(Locale.ROOT);
    }

    private ResponseStatusException duplicateEmailException() {

        return new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Email already exists"
        );
    }
}
