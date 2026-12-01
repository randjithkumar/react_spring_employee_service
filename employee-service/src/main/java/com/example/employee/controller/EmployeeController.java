
package com.example.employee.controller;

import com.example.employee.dto.EmployeeRequest;
import com.example.employee.dto.PageResponse;
import com.example.employee.entity.Employee;
import com.example.employee.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping
    public List<Employee> getAllEmployees() {

        return service.getAllEmployees();
    }

    @GetMapping("/{id}")
    public Employee getEmployeeById(
            @PathVariable UUID id) {

        return service.getEmployeeById(id);
    }

    @PostMapping
    public ResponseEntity<Employee> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        Employee employee = service.createEmployee(request);

        return ResponseEntity
            .created(URI.create(
                "/api/employees/" + employee.getId()
            ))
            .body(employee);
    }

    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable UUID id,
            @Valid @RequestBody EmployeeRequest request) {

        return service.updateEmployee(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable UUID id) {

        service.deleteEmployee(id);

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/page")
    public PageResponse<Employee> getEmployeePage(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "")
            String search,

            @RequestParam(defaultValue = "name")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction

    ) {

        return service.getEmployeePage(
                page,
                size,
                search,
                sortBy,
                direction
        );
    }

}
