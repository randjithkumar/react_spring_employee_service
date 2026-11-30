
package com.example.employee.dto;

import jakarta.validation.constraints.*;

public record EmployeeRequest(

        @NotBlank(message = "Employee name is required")
        @Size(min = 3, max = 100,
                message = "Name must contain 3 to 100 characters")
        String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 100,
                message = "Department must contain 2 to 100 characters")
        String department

) {

    public EmployeeRequest {

        name = name == null ? null : name.strip();

        email = email == null ? null : email.strip();

        department = department == null
                ? null
                : department.strip();
    }
}
