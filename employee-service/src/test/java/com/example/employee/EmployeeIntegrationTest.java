
package com.example.employee;



import com.example.employee.repository.EmployeeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

// Remove:
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

// Add:
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class EmployeeIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17.7");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository repository;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void cleanDatabase() {

        repository.deleteAll();

    }

    private RequestPostProcessor admin() {

        return jwt().authorities(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        );

    }

    private RequestPostProcessor viewer() {

        return jwt().authorities(
                new SimpleGrantedAuthority("ROLE_VIEWER")
        );

    }

    private static final String EMPLOYEE_JSON = """
        {
          "name": "John Smith",
          "email": "john@example.com",
          "department": "IT"
        }
        """;

    @Test
    void shouldCreateEmployee() throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.name").value("John Smith"));

    }

    @Test
    void shouldRetrieveEmployees() throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isCreated());

        mockMvc.perform(
                get("/api/employees")
                    .with(viewer())
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("John Smith"));

    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isCreated());

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isConflict());

    }

    @Test
    void shouldRejectInvalidEmployee() throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content("""
                        {
                          "name": "",
                          "email": "invalid-email",
                          "department": ""
                        }
                        """)
        )
        .andExpect(status().isBadRequest());

    }

    @Test
    void shouldRejectUnauthenticatedRequest()
            throws Exception {

        mockMvc.perform(
                get("/api/employees")
        )
        .andExpect(status().isUnauthorized());

    }

    @Test
    void shouldPreventViewerFromCreatingEmployee()
            throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(viewer())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isForbidden());

    }

    @Test
    void shouldUpdateEmployee() throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isCreated());

        var employee = repository.findAll().getFirst();

        mockMvc.perform(
                put("/api/employees/" + employee.getId())
                    .with(admin())
                    .contentType("application/json")
                    .content("""
                        {
                          "name": "John Smith",
                          "email": "john@example.com",
                          "department": "Engineering"
                        }
                        """)
        )
        .andExpect(status().isOk())
        .andExpect(
            jsonPath("$.department").value("Engineering")
        );

    }

    @Test
    void shouldDeleteEmployee() throws Exception {

        mockMvc.perform(
                post("/api/employees")
                    .with(admin())
                    .contentType("application/json")
                    .content(EMPLOYEE_JSON)
        )
        .andExpect(status().isCreated());

        var employee = repository.findAll().getFirst();

        mockMvc.perform(
                delete("/api/employees/" + employee.getId())
                    .with(admin())
        )
        .andExpect(status().isNoContent());

        mockMvc.perform(
                get("/api/employees/" + employee.getId())
                    .with(admin())
        )
        .andExpect(status().isNotFound());

    }
}
