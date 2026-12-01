# Employee Service
### Microservice to interact with the employee-crud reactjs app.
### Runs with Spring Boot 4.2.0 using JDK 21.
=======

## Covered in Lesson 10, 11

## Keycloak Authentication and Authorisation Management

## Running Docker before running Spring Boot
```
    docker compose up -d
    ocker compose -f docker-compose.keycloak.yml up -d
    docker ps
    docker start employee-keycloak
    mvn clean spring-boot:run
```
